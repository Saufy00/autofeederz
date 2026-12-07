package com.vierro.app

import com.vierro.app.ui.mock.AssignmentSource
import com.vierro.app.ui.mock.ExportFormat
import com.vierro.app.ui.mock.PendingConfirmation
import com.vierro.app.ui.mock.TransportMode
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.computeCatAnalytics
import com.vierro.app.ui.mock.decodeBase64ToHex
import com.vierro.app.ui.mock.decodeFaultBitmask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockVierroControllerTest {
    @Test
    fun catalogContainsAll35UniqueHardwareDps() {
        val controller = VierroMockController()
        val ids = controller.state.dps.map { it.id }
        assertEquals(35, ids.size)
        assertEquals(35, ids.toSet().size)
    }

    @Test
    fun decodeFaultBitmaskMapsAllThreeHardwareBits() {
        val healthy = decodeFaultBitmask(0)
        assertTrue(healthy.isHealthy)

        val motorOnly = decodeFaultBitmask(1)
        assertTrue(motorOnly.motorFault)
        assertFalse(motorOnly.programFault)
        assertFalse(motorOnly.gSensorFault)

        val allFaults = decodeFaultBitmask(7)
        assertTrue(allFaults.motorFault)
        assertTrue(allFaults.programFault)
        assertTrue(allFaults.gSensorFault)
        assertFalse(allFaults.isHealthy)
    }

    @Test
    fun emptyLitterAndCalibrationRequireConfirmationBeforeMutation() {
        val controller = VierroMockController()

        controller.toggleBooleanDp(102)
        assertFalse(controller.state.dpBool(102))
        assertEquals(PendingConfirmation.EmptyLitter, controller.state.pendingConfirmation)

        controller.confirmPendingAction()
        assertTrue(controller.state.dpBool(102))
        assertNull(controller.state.pendingConfirmation)

        controller.toggleBooleanDp(115)
        assertFalse(controller.state.dpBool(115))
        assertEquals(PendingConfirmation.WeightCalibration, controller.state.pendingConfirmation)

        controller.dismissPendingAction()
        assertFalse(controller.state.dpBool(115))
        assertNull(controller.state.pendingConfirmation)
    }

    @Test
    fun cleanCycleDisarmsAndRearmsInductionCleanAndAutoDeodorizes() {
        val controller = VierroMockController()

        controller.startCleanCycle()
        assertTrue(controller.state.dpBool(101))
        assertFalse(controller.state.dpBool(105))

        controller.finishCleanCycle()
        assertFalse(controller.state.dpBool(101))
        assertTrue(controller.state.dpBool(120))
        assertTrue(controller.state.dpBool(105))
    }

    @Test
    fun simulatedOverlappingVisitIsAmbiguousUntilManuallyReassigned() {
        val controller = VierroMockController()
        val beforeCount = controller.state.visits.size

        controller.simulateCatVisit(weightGrams = 4420, durationSec = 18)
        assertEquals(beforeCount + 1, controller.state.visits.size)

        val newest = controller.state.visits.first()
        assertEquals(AssignmentSource.AMBIGUOUS, newest.assignmentSource)
        assertNull(newest.catId)

        controller.reassignVisit(newest.id, "cat_mochi")
        val updated = controller.state.visits.first { it.id == newest.id }
        assertEquals("cat_mochi", updated.catId)
        assertEquals(AssignmentSource.MANUAL, updated.assignmentSource)
    }

    @Test
    fun rawDpWriteTracksModifiedResetAndSnapshotJson() {
        val controller = VierroMockController()
        assertTrue(controller.state.modifiedDpIds.isEmpty())

        controller.updateIntDp(117, 99)
        assertEquals(30, controller.state.dpInt(117))
        assertTrue(117 in controller.state.modifiedDpIds)

        controller.requestRawDpWrite(128, "222222")
        assertTrue(controller.state.pendingConfirmation is PendingConfirmation.RawDpWrite)
        assertEquals("111111", controller.state.dp(128).value)

        controller.confirmPendingAction()
        assertEquals("222222", controller.state.dp(128).value)
        assertTrue(128 in controller.state.modifiedDpIds)
        assertEquals("WRITE", controller.state.dpActivityLog.first().direction)

        val snapshot = controller.buildDpSnapshotJson()
        assertTrue(snapshot.contains("\"id\":128"))

        controller.resetModifiedDps()
        assertTrue(controller.state.modifiedDpIds.isEmpty())
        assertEquals("111111", controller.state.dp(128).value)
    }

    @Test
    fun decodeBase64ToHexFormatsAndHandlesInvalidInput() {
        assertEquals("01", decodeBase64ToHex("AQ=="))
        assertEquals("00 08 00 00", decodeBase64ToHex("AAgAAA=="))
        assertEquals("Invalid Base64", decodeBase64ToHex("!!!"))
    }

    @Test
    fun transportCycleAndExportPreviewProduceValidOutput() {
        val controller = VierroMockController()
        assertEquals(TransportMode.LOCAL, controller.state.transportMode)
        controller.cycleTransportMode()
        assertEquals(TransportMode.CLOUD, controller.state.transportMode)

        val csv = controller.buildExportPreview(ExportFormat.CSV)
        assertTrue(csv.startsWith("id,cat,status,weight_g"))
        val json = controller.buildExportPreview(ExportFormat.JSON)
        assertTrue(json.startsWith("[") && json.endsWith("]"))
    }

    @Test
    fun analyticsComputesSevenDayCountsTimeBucketsAndCatWeightTrend() {
        val controller = VierroMockController()
        val allSummary =
            computeCatAnalytics(
                visits = controller.state.visits,
                cats = controller.state.cats,
                selectedCatId = null,
            )
        assertEquals(7, allSummary.dailyCounts.size)
        assertEquals(16, allSummary.totalVisits7d)
        assertEquals(16, allSummary.timeBuckets.sumOf { it.count })
        assertTrue(allSummary.weightTrend.isEmpty())

        val oyenSummary =
            computeCatAnalytics(
                visits = controller.state.visits,
                cats = controller.state.cats,
                selectedCatId = "cat_oyen",
            )
        assertEquals("Oyen", oyenSummary.scopeLabel)
        assertEquals(6, oyenSummary.totalVisits7d)
        assertTrue(oyenSummary.weightTrend.size >= 2)
        assertEquals(65, oyenSummary.weightDeltaGrams)

        val ambiguousId = controller.state.visits.first().id
        controller.reassignVisit(ambiguousId, "cat_oyen")
        val updatedOyen =
            computeCatAnalytics(
                visits = controller.state.visits,
                cats = controller.state.cats,
                selectedCatId = "cat_oyen",
            )
        assertEquals(7, updatedOyen.totalVisits7d)
    }
}
