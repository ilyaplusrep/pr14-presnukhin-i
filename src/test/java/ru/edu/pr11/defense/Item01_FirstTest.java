package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 1. Первый модульный тест: EmployeePerformance(100000, 80, 4, 2) → calculate() → 15000 ± 0.01.
// Объекты создаются внутри метода: record через канонический конструктор, сервис через new.
// 15000 = 100000 × 0.15: KPI 80 попадает в повышенный коэффициент, рейтинг 4 и стаж 2 надбавок не дают.
// Запуск: run_item.bat 1  или зелёная стрелка у класса в IDEA.
@DisplayName("Пункт 1: первый модульный тест")
class Item01_FirstTest {

    @Test
    @DisplayName("100000, 80, 4, 2 → 15000")
    void typicalBonus() {
        // Arrange
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();
        // Act
        double bonus = calculator.calculate(performance);
        // Assert
        assertEquals(15000, bonus, 0.01);
    }
}
