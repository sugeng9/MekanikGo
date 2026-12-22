package com.example.mekanikgo.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BengkelHelperTest {

    @Test
    fun konversiKeMenit_parsesValidAndRejectsInvalid() {
        assertEquals(480, BengkelHelper.konversiKeMenit("08:00"))
        assertEquals(1050, BengkelHelper.konversiKeMenit("17.30"))
        assertNull(BengkelHelper.konversiKeMenit("25:00"))
        assertNull(BengkelHelper.konversiKeMenit("invalid"))
    }

    @Test
    fun apakahBengkelBuka_handlesNormalOvernightAndEqualHours() {
        assertTrue(BengkelHelper.apakahBengkelBuka("08:00", "17:00", 10 * 60))
        assertFalse(BengkelHelper.apakahBengkelBuka("08:00", "17:00", 18 * 60))
        assertTrue(BengkelHelper.apakahBengkelBuka("20:00", "04:00", 23 * 60))
        assertFalse(BengkelHelper.apakahBengkelBuka("08:00", "08:00", 8 * 60))
    }
}
