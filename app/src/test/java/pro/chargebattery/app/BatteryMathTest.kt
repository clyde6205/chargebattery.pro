package pro.chargebattery.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryMathTest {
    @Test fun voltageFormatting() {
        assertEquals("4.200 V", BatteryMath.voltage(4200))
    }

    @Test fun unsupportedCurrentIsNotReportedAsARealReading() {
        assertNull(BatteryMath.currentMilliamps(Int.MIN_VALUE))
        assertNull(BatteryMath.powerWatts(3900, Int.MIN_VALUE))
    }

    @Test fun supportedCurrentIsConvertedToMilliamps() {
        assertEquals(1250, BatteryMath.currentMilliamps(1_250_000)!!)
        assertEquals(-420, BatteryMath.currentMilliamps(-420_000)!!)
    }

    @Test fun powerCalculationHandlesBothCurrentDirections() {
        assertEquals(7.56, BatteryMath.powerWatts(4200, 1_800_000)!!, 0.001)
        assertEquals(7.56, BatteryMath.powerWatts(4200, -1_800_000)!!, 0.001)
    }

    @Test fun invalidVoltageMakesPowerUnavailable() {
        assertNull(BatteryMath.powerWatts(0, 200_000))
        assertNull(BatteryMath.powerWatts(-1, 200_000))
    }

    @Test fun rejectsInvalidEstimate() {
        assertEquals(-1, BatteryMath.estimateMinutes(4000, 50, 0))
    }

    @Test fun estimateMinutes() {
        assertEquals(60, BatteryMath.estimateMinutes(4000, 50, 2000))
    }
}
