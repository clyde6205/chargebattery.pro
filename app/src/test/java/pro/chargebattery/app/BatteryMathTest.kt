package pro.chargebattery.app
import org.junit.Assert.assertEquals
import org.junit.Test
class BatteryMathTest {
 @Test fun voltageFormatting(){ assertEquals("4.200 V",BatteryMath.voltage(4200)) }
 @Test fun powerCalculation(){ assertEquals(7.56,BatteryMath.powerWatts(4200,1800000),0.001) }
 @Test fun rejectsInvalidEstimate(){ assertEquals(-1,BatteryMath.estimateMinutes(4000,50,0)) }
 @Test fun estimateMinutes(){ assertEquals(60,BatteryMath.estimateMinutes(4000,50,2000)) }
}
