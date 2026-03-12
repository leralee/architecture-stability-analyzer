package com.leralee.archanalyzer.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Вспомогательные функции для расчетов перцентилей.
 */
public final class PercentileUtils {
    private PercentileUtils() {
    }

    public static double percentile(List<Double> values, double percentile) {
        if (values == null || values.isEmpty()) {
            return 0.0;
        }
        List<Double> copy = new ArrayList<>(values);
        copy.sort(Comparator.naturalOrder());

        if (copy.size() == 1) {
            return copy.get(0);
        }

        double rank = percentile * (copy.size() - 1);
        int lowerIndex = (int) Math.floor(rank);
        int upperIndex = (int) Math.ceil(rank);

        if (lowerIndex == upperIndex) {
            return copy.get(lowerIndex);
        }

        double lower = copy.get(lowerIndex);
        double upper = copy.get(upperIndex);
        double fraction = rank - lowerIndex;
        return lower + (upper - lower) * fraction;
    }
}
