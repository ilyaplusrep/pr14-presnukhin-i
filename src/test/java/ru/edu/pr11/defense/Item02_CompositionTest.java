package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 2. Составное правило R1: EmployeePerformance(100000, 80, 5, 6) → 22000.
// KPI 80 → базовый 0.15, рейтинг 5 → +0.05, стаж 6 (> 5) → +0.02. Коэффициенты складываются: 0.22 × 100000.
// Если одна надбавка не учтена, получим 20000 или 17000 — тест покажет expected 22000, but was ...
@DisplayName("Пункт 2: композиция коэффициентов (R1)")
class Item02_CompositionTest {

    @Test
    @DisplayName("100000, 80, 5, 6 → 0.15 + 0.05 + 0.02 = 22000")
    void allFactorsAreSummed() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 5, 6);
        BonusCalculator calculator = new BonusCalculator();

        double bonus = calculator.calculate(performance);

        assertEquals(22000, bonus, 0.01);
    }
}
