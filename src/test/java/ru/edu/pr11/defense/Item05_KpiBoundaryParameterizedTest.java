package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 5. Параметризованная граница KPI (R3): @ParameterizedTest + @CsvSource.
// Каждая строка @CsvSource — отдельный запуск метода: значения по порядку попадают в параметры
// salary, kpi, rating, years, expected. Объект сотрудника создаётся заново при каждом запуске.
// 79.99 < 80 → 0.05 → 5000; 80.00 >= 80 → 0.15 → 15000. В отчёте видно два отдельных результата [1] и [2].
@DisplayName("Пункт 5: параметризованная граница KPI (R3)")
class Item05_KpiBoundaryParameterizedTest {

    @ParameterizedTest(name = "[{index}] KPI {1} → {4}")
    @CsvSource({
            "100000, 79.99, 4, 2, 5000",
            "100000, 80.00, 4, 2, 15000"
    })
    void kpiBoundary(double salary, double kpi, int rating, int years, double expected) {
        EmployeePerformance performance = new EmployeePerformance(salary, kpi, rating, years);
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(expected, calculator.calculate(performance), 0.01);
    }
}
