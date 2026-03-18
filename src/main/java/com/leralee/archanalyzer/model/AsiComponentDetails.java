package com.leralee.archanalyzer.model;

/**
 * Детализация одного компонента риска в формуле ASI.
 *
 * @param rawValue        исходное значение метрики
 * @param normalizedValue нормализованное значение в диапазоне [0..1]
 * @param weight          вес компонента в формуле
 * @param contribution    итоговый вклад компонента в риск-часть ASI
 */
public record AsiComponentDetails(
        double rawValue,
        double normalizedValue,
        double weight,
        double contribution
) {
}

