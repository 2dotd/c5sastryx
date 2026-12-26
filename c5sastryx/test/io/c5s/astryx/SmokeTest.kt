package io.c5s.astryx

import kotlin.test.Test
import kotlin.test.assertEquals

class SmokeTest {
    @Test
    fun versionIsSet() {
        assertEquals("0.1.0", C5Sastryx.VERSION)
    }
}