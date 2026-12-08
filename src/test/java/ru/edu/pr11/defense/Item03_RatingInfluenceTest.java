package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 3. Влияние рейтинга: (100000, 80, 4, 2) → 15000 и (100000, 80, 5, 2) → 20000, разница 5000.
// Меняется только рейтинг, остальные поля одинаковые — так разница показывает вклад одного фактора:
// рейтинг 5 даёт +0.05, а 0.05 × 100000 = 5000. Три утверждения: оба результата и их разность.
@DisplayName("Пункт 3: влияние рейтинга на премию")
class Item03_RatingInfluenceTest {

    @Test
    @DisplayName("рейтинг 4 → 15000, рейтинг 5 → 20000, разница 5000")
    void ratingFiveAddsFivePercent() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance rating4 = new EmployeePerformance(100000, 80, 4, 2);
        EmployeePerformance rating5 = new EmployeePerformance(100000, 80, 5, 2);

        double bonus4 = calculator.calculate(rating4);
        double bonus5 = calculator.calculate(rating5);

        assertEquals(15000, bonus4, 0.01);
        assertEquals(20000, bonus5, 0.01);
        assertEquals(5000, bonus5 - bonus4, 0.01);
    }
}
