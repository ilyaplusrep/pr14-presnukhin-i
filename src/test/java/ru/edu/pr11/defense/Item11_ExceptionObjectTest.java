package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 11. assertThrows возвращает объект брошенного исключения ожидаемого типа (generic <T>).
// Аргументы: класс ожидаемого исключения и Executable-лямбда. assertNotNull подтверждает, что объект получен.
// Текст сообщения не проверяем: контракт — тип исключения, а формулировка может меняться.
@DisplayName("Пункт 11: объект исключения из assertThrows")
class Item11_ExceptionObjectTest {

    @Test
    @DisplayName("KPI −1 → получен объект IllegalArgumentException")
    void exceptionObjectIsReturned() {
        EmployeePerformance performance = new EmployeePerformance(100000, -1, 4, 2);
        BonusCalculator calculator = new BonusCalculator();

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));

        assertNotNull(exception);
    }
}
