package pro.chargebattery.app.util;

/**
 * Pure Java numerical helper for ChargeBattery.pro™ telemetry math.
 * Safe across all Android API levels (24+).
 */
public final class BatteryMathHelper {

    private BatteryMathHelper() {}

    /** Computes instantaneous power in Watts from millivolts and microamps. */
    public static double calculatePowerWatts(int voltageMv, int currentMicroAmps) {
        double volts = voltageMv / 1000.0;
        double amps = Math.abs(currentMicroAmps) / 1_000_000.0;
        return Math.round((volts * amps) * 100.0) / 100.0;
    }

    /** Formats millivolts into 3-decimal precision string (e.g. "4.182 V"). */
    public static String formatVoltage(int voltageMv) {
        return String.format(java.util.Locale.US, "%.3f V", voltageMv / 1000.0);
    }

    /** Computes estimated time remaining in minutes from capacity mAh and draw mA. */
    public static int estimateMinutesRemaining(int designCapacityMah, int levelPct, int drawMa) {
        if (drawMa <= 10 || levelPct <= 0) return -1;
        double remainingMah = (designCapacityMah * levelPct) / 100.0;
        return (int) Math.round((remainingMah / Math.abs(drawMa)) * 60.0);
    }
}
