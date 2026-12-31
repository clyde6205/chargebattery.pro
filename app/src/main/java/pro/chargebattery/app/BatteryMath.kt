package pro.chargebattery.app
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
object BatteryMath {
 fun powerWatts(voltageMv:Int,currentMicroAmps:Int):Double = ((voltageMv/1000.0)*(abs(currentMicroAmps)/1_000_000.0)*100.0).roundToInt()/100.0
 fun voltage(voltageMv:Int):String = String.format(Locale.US,"%.3f V",voltageMv/1000.0)
 fun estimateMinutes(capacityMah:Int,levelPercent:Int,drawMa:Int):Int { if(capacityMah<=0||drawMa<=10||levelPercent<=0)return -1; return ((capacityMah*(levelPercent.coerceIn(0,100)/100.0)/abs(drawMa))*60.0).roundToInt() }
 fun temperatureC(tenthsC:Int):Double = tenthsC/10.0
}
