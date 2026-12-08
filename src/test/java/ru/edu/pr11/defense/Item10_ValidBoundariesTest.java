package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 10. Допустимые граничные значения: зарплата 0, KPI 0 и 100, рейтинг 1 и 5, стаж 0.
// Значение на границе допустимо и не должно давать исключение — это отдельный класс эквивалентности,
// поэтому проверяется отдельно от некорректных −1, 101, 0, 6.
@DisplayName("Пункт 10: допустимые границы входных данных (R2)")
class Item10_ValidBoundariesTest {

    @Test
    @DisplayName("salary 0 → 0")
    void zeroSalary() {
        assertEquals(0, new BonusCalculator().calculate(new EmployeePerformance(0, 80, 4, 2)), 0.01);
    }

    @Test
    @DisplayName("KPI 0 → 5000")
    void kpiZero() {
        assertEquals(5000, new BonusCalculator().calculate(new EmployeePerformance(100000, 0, 4, 2)), 0.01);
    }

    @Test
    @DisplayName("KPI 100 → 15000")
    void kpiHundred() {
        assertEquals(15000, new BonusCalculator().calculate(new EmployeePerformance(100000, 100, 4, 2)), 0.01);
    }

    @Test
    @DisplayName("rating 1 → 15000")
    void ratingOne() {
        assertEquals(15000, new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 1, 2)), 0.01);
    }

    @Test
    @DisplayName("rating 5 → 20000")
    void ratingFive() {
        assertEquals(20000, new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 5, 2)), 0.01);
    }

    @Test
    @DisplayName("years 0 → 15000")
    void yearsZero() {
        assertEquals(15000, new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 4, 0)), 0.01);
    }
}
