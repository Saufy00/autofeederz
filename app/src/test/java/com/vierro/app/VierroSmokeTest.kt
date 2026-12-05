package com.vierro.app

import org.junit.Assert.assertTrue
import org.junit.Test

class VierroSmokeTest {
    @Test
    fun applicationIdMatchesNamespaceContract() {
        assertTrue(BuildConfig.APPLICATION_ID.startsWith("com.vierro.app"))
    }
}
