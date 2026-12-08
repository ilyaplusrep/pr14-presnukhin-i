package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 6. assertThrows для зарплаты −1 (R2, дефект 1).
// Лямбда () -> calculator.calculate(performance) — действие, которое JUnit выполняет внутри assertThrows.
// Успех — это возникновение IllegalArgumentException. Исходный код молча возвращал 0, и тест был красным.
@DisplayName("Пункт 6: отрицательная зарплата отклоняется (R2)")
class Item06_NegativeSalaryTest {

    @Test
    @DisplayName("salary −1 → IllegalArgumentException")
    void negativeSalaryMustBeRejected() {
        EmployeePerformance performance = new EmployeePerformance(-1, 80, 4, 2);
        BonusCalculator calculator = new BonusCalculator();

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }
}
