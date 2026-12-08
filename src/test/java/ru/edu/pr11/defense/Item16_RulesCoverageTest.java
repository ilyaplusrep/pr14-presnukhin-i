package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 16. Соответствие тестов правилам R1–R5. Каждый @Nested-блок — одно правило, отчёт группируется по ним.
// Сопоставление с BonusCalculatorTest:
//   R1 — typicalBonusAtKpi80, rateCompositionTest, ratingFiveAddsBonus, yearsBonusStartsAfterFiveYears, addCompositionTest
//   R2 — negativeSalary/negativeKpi/kpiAbove100/ratingOutOfRange/negativeYearsMustBeRejected, validBoundaryValues
//   R3 — boundaryAtEightyPercent, kpiBoundaryParameterized
//   R4 — testOrderIndependenceTest (и все методы: нет общего состояния)
//   R5 — по методу на дефект 1–5
// Найденный пробел: KPI выше 100 (дефект 5) в каркасе не был описан — добавлен kpiAbove100MustBeRejected.
// Много тестов ≠ полнота: без 79.99/80.00 двадцать тестов в середине диапазона не поймали бы > 80.
@DisplayName("Пункт 16: тесты по правилам R1–R5")
class Item16_RulesCoverageTest {

    @Nested
    @DisplayName("R1 — состав премии")
    class R1 {
        @Test
        @DisplayName("0.15 + 0.05 + 0.02 → 22000")
        void composition() {
            assertEquals(22000, new BonusCalculator().calculate(new EmployeePerformance(100000, 80, 5, 6)), 0.01);
        }
    }

    @Nested
    @DisplayName("R2 — некорректные данные отклоняются")
    class R2 {
        @ParameterizedTest(name = "{0}, {1}, {2}, {3} → исключение")
        @CsvSource({"-1, 80, 4, 2", "100000, -1, 4, 2", "100000, 101, 4, 2", "100000, 80, 0, 2", "100000, 80, 4, -1"})
        void rejected(double salary, double kpi, int rating, int years) {
            EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);
            assertThrows(IllegalArgumentException.class, () -> new BonusCalculator().calculate(p));
        }
    }

    @Nested
    @DisplayName("R3 — граница KPI 80.00")
    class R3 {
        @Test
        @DisplayName("79.99 → 5000, 80.00 → 15000")
        void boundary() {
            BonusCalculator calculator = new BonusCalculator();
            assertEquals(5000, calculator.calculate(new EmployeePerformance(100000, 79.99, 4, 2)), 0.01);
            assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80.00, 4, 2)), 0.01);
        }
    }

    @Nested
    @DisplayName("R4 — независимость")
    class R4 {
        @Test
        @DisplayName("свои данные, тот же результат при повторе")
        void independent() {
            BonusCalculator calculator = new BonusCalculator();
            EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
            assertEquals(calculator.calculate(p), calculator.calculate(p), 0.01);
        }
    }

    @Nested
    @DisplayName("R5 — дефект 1 отдельно: salary −1 не превращается в 0")
    class R5 {
        @Test
        @DisplayName("salary −1 → исключение, а не 0")
        void negativeSalaryIsNotZero() {
            EmployeePerformance p = new EmployeePerformance(-1, 80, 4, 2);
            assertThrows(IllegalArgumentException.class, () -> new BonusCalculator().calculate(p));
        }
    }
}
