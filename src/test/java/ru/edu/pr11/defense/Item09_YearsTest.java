package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 9. Стаж: −1 отклоняется (assertThrows), 0 допустим (assertEquals 15000).
// Вместе два теста задают ограничение years >= 0 с обеих сторон границы. При 0 надбавки нет (нужно > 5).
@DisplayName("Пункт 9: отрицательный и нулевой стаж (R2)")
class Item09_YearsTest {

    @Test
    @DisplayName("years −1 → IllegalArgumentException")
    void negativeYearsMustBeRejected() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, -1);
        BonusCalculator calculator = new BonusCalculator();

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    @DisplayName("years 0 → 15000")
    void zeroYearsIsAllowed() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, 0);
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(15000, calculator.calculate(performance), 0.01);
    }
}
