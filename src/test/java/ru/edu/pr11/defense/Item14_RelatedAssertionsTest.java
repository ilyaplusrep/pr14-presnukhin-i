package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 14. Несколько связанных утверждений в одном тесте: 15000, 20000 и разница 5000.
// Все три описывают одно поведение — влияние рейтинга, поэтому допустимы в одном методе.
// Разделять на отдельные методы нужно, когда утверждения проверяют разные самостоятельные правила (см. пункт 13).
@DisplayName("Пункт 14: связанные утверждения в одном тесте")
class Item14_RelatedAssertionsTest {

    @Test
    @DisplayName("рейтинг 4 и 5: 15000, 20000, разница 5000")
    void ratingComparison() {
        BonusCalculator calculator = new BonusCalculator();
        double first = calculator.calculate(new EmployeePerformance(100000, 80, 4, 2));
        double second = calculator.calculate(new EmployeePerformance(100000, 80, 5, 2));

        assertEquals(15000, first, 0.01);
        assertEquals(20000, second, 0.01);
        assertEquals(5000, second - first, 0.01);
    }
}
