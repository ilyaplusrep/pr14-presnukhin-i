package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 13. Один самостоятельный дефект — один тестовый метод (R5).
// Если сложить все проверки в один метод, первый же упавший assert скроет остальные, и по отчёту не понять,
// какое ограничение нарушено. Отдельные методы локализуют ошибку по имени. Параметризованный тест —
// это несколько наборов данных одного правила (например, рейтинг 0 и 6), а не смесь разных дефектов.
@DisplayName("Пункт 13: отдельный тест на каждый дефект (R5)")
class Item13_SeparateDefectsTest {

    @Test
    @DisplayName("KPI −1 → IllegalArgumentException")
    void negativeKpi() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, -1, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    @DisplayName("KPI 101 → IllegalArgumentException")
    void kpiAbove100() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 101, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    @DisplayName("salary −1 → IllegalArgumentException")
    void negativeSalary() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(-1, 80, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    @DisplayName("rating 6 → IllegalArgumentException")
    void invalidRating() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, 6, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    @DisplayName("years −1 → IllegalArgumentException")
    void negativeYears() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, -1);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }
}
