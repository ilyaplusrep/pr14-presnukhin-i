package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 7. Диапазон KPI 0–100 (R2): параметризованный тест с −1 и 101.
// −1 нарушает нижнюю границу, 101 — верхнюю одного и того же диапазона. Это проверка допустимости
// значения (исключение), а не выбор коэффициента на границе 80 (там исключения нет, меняется ставка).
@DisplayName("Пункт 7: KPI вне диапазона 0–100 (R2)")
class Item07_KpiRangeParameterizedTest {

    @ParameterizedTest(name = "[{index}] KPI {0} → IllegalArgumentException")
    @CsvSource({"-1", "101"})
    void kpiOutOfRange(double kpi) {
        EmployeePerformance performance = new EmployeePerformance(100000, kpi, 4, 2);
        BonusCalculator calculator = new BonusCalculator();

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }
}
