package einstein.subtle_effects.util;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class MathUtil {

    public static double nextNonAbsDouble(RandomSource random) {
        return random.nextDouble() * nextSign(random);
    }

    public static double nextNonAbsDouble(RandomSource random, double max) {
        return nextDouble(random, max) * nextSign(random);
    }

    public static double nextNonAbsDouble(RandomSource random, double min, double max) {
        return Mth.nextDouble(random, min, max) * nextSign(random);
    }

    public static double nextDouble(RandomSource random, double max) {
        return Mth.nextDouble(random, 0, max);
    }

    public static int nextSign(RandomSource random) {
        return random.nextBoolean() ? 1 : -1;
    }

    // Minecraft 26.4 removed Mth.clamp. Same behaviour as the 26.3 version, which (unlike Math.clamp) does not throw when min > max
    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    public static float toRadians(float degrees) {
        return degrees * Mth.DEG_TO_RAD;
    }

    public static String formatOrdinal(long number) {
        String stringValue = String.valueOf(number);
        if (stringValue.endsWith("1") && !stringValue.endsWith("11")) {
            return stringValue + "st";
        }
        else if (stringValue.endsWith("2") && !stringValue.endsWith("12")) {
            return stringValue + "nd";
        }
        else if (stringValue.endsWith("3") && !stringValue.endsWith("13")) {
            return stringValue + "rd";
        }
        return stringValue + "th";
    }
}
