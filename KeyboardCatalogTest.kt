package com.gerson.arrangerstylestudio.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardCatalogTest {
    @Test
    fun hasRequestedKorgModels() {
        val names = KeyboardCatalog.modelsFor(Brand.KORG).map { it.name }
        listOf("PA50", "MicroArranger", "PA300", "PA600", "PA700", "PA900").forEach {
            assertTrue("Missing $it", it in names)
        }
    }

    @Test
    fun hasRequestedYamahaModels() {
        val names = KeyboardCatalog.modelsFor(Brand.YAMAHA).map { it.name }
        listOf("PSR-E403", "PSR-E423", "PSR-E473", "PSR-SX700", "PSR-SX720", "PSR-SX900").forEach {
            assertTrue("Missing $it", it in names)
        }
    }

    @Test
    fun bothBrandsHaveEightTracks() {
        assertEquals(8, INSTRUMENT_TRACKS.size)
    }
}
