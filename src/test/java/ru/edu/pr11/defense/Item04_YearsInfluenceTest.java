package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 4. Влияние стажа: (100000, 80, 4, 5) → 15000 и (100000, 80, 4, 6) → 17000, разница 2000.
// Правило years > 5: при 5 годах надбавки нет, при 6 есть +0.02. Если в коде написать years >= 5,
// первый результат станет 17000 и тест упадёт — он ловит ошибку оператора на границе 5/6.
@DisplayName("Пункт 4: влияние стажа на премию")
class Item04_YearsInfluenceTest {

    @Test
    @DisplayName("стаж 5 → 15000, стаж 6 → 17000, разница 2000")
    void yearsBonusStartsAfterFive() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance years5 = new EmployeePerformance(100000, 80, 4, 5);
        EmployeePerformance years6 = new EmployeePerformance(100000, 80, 4, 6);

        double bonus5 = calculator.calculate(years5);
        double bonus6 = calculator.calculate(years6);

        assertEquals(15000, bonus5, 0.01);
        assertEquals(17000, bonus6, 0.01);
        assertEquals(2000, bonus6 - bonus5, 0.01);
    }
}
