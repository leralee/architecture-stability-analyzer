package com.leralee.archanalyzer.util;

/**
 * Утилита интерпретации ASI по уровням архитектурной устойчивости.
 */
public final class AsiInterpretationUtils {
    private AsiInterpretationUtils() {
    }

    /**
     * Возвращает уровень устойчивости по шкале:
     * 0.0-0.3 низкая, 0.3-0.6 средняя, 0.6-1.0 высокая.
     */
    public static String level(double asi) {
        double value = clamp01(asi);
        if (value < 0.3) {
            return "низкая";
        }
        if (value < 0.6) {
            return "средняя";
        }
        return "высокая";
    }

    /**
     * Возвращает читаемую шкалу интерпретации ASI.
     */
    public static String scaleText() {
        return "0.0-0.3: низкая, 0.3-0.6: средняя, 0.6-1.0: высокая";
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}

