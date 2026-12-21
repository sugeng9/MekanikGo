package com.example.mekanikgo

import com.example.mekanikgo.util.GeocoderHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GeocoderHelperTest {

    @Test
    fun isValidCoordinate_returnsTrueForValidAndBoundaryValues() {
        assertTrue(GeocoderHelper.isValidCoordinate(0.0, 0.0))
        assertTrue(GeocoderHelper.isValidCoordinate(-6.2088, 106.8456))
        assertTrue(GeocoderHelper.isValidCoordinate(-90.0, -180.0))
        assertTrue(GeocoderHelper.isValidCoordinate(90.0, 180.0))
    }

    @Test
    fun isValidCoordinate_returnsFalseForOutOfRangeAndNonFiniteValues() {
        assertFalse(GeocoderHelper.isValidCoordinate(90.1, 106.8))
        assertFalse(GeocoderHelper.isValidCoordinate(-90.1, 106.8))
        assertFalse(GeocoderHelper.isValidCoordinate(-6.2, 180.1))
        assertFalse(GeocoderHelper.isValidCoordinate(-6.2, -180.1))
        assertFalse(GeocoderHelper.isValidCoordinate(Double.NaN, 106.8))
        assertFalse(GeocoderHelper.isValidCoordinate(-6.2, Double.POSITIVE_INFINITY))
        assertFalse(GeocoderHelper.isValidCoordinate(Double.NEGATIVE_INFINITY, 106.8))
    }

    @Test
    fun isValidLocationName_rejectsBlankAndAcceptsNonBlankText() {
        assertTrue(GeocoderHelper.isValidLocationName("Jl. Sudirman No. 1"))
        assertTrue(GeocoderHelper.isValidLocationName("  Bengkalis  "))
        assertFalse(GeocoderHelper.isValidLocationName(""))
        assertFalse(GeocoderHelper.isValidLocationName("   \n\t  "))
    }

    @Test
    fun firstNonBlankAddressLine_returnsNullForNullAddress() {
        assertNull(GeocoderHelper.firstNonBlankAddressLine(null))
    }
}