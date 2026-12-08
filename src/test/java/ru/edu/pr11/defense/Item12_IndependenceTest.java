package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 12. Независимость тестов (R4). Нет полей класса и static-состояния: каждый метод сам создаёт
// EmployeePerformance и BonusCalculator. Поэтому любой метод можно запустить отдельно
// (mvn test -Dtest=Item12_IndependenceTest#bonusIs15000) или вместе с классом — результат одинаковый.
@DisplayName("Пункт 12: независимость тестов (R4)")
class Item12_IndependenceTest {

    @Test
    @DisplayName("100000, 80, 4, 2 → 15000 (запускается отдельно)")
    void bonusIs15000() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(15000, calculator.calculate(performance), 0.01);
    }

    @Test
    @DisplayName("другой расчёт не влияет на соседний тест")
    void otherCalculation() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 5, 6);
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(22000, calculator.calculate(performance), 0.01);
    }
}
