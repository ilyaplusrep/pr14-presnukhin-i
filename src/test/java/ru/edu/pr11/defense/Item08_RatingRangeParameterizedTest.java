package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertThrows;

// Пункт 8. Границы рейтинга 1–5 (R2, дефект 3): параметризованный тест с 0 и 6.
// Неизменны salary 100000, KPI 80, стаж 2; меняется только рейтинг. Проверка диапазона (исключение)
// отличается от надбавки за рейтинг 5 (+0.05): 5 — допустимое значение и одновременно условие надбавки.
@DisplayName("Пункт 8: рейтинг вне диапазона 1–5 (R2)")
class Item08_RatingRangeParameterizedTest {

    @ParameterizedTest(name = "[{index}] rating {0} → IllegalArgumentException")
    @CsvSource({"0", "6"})
    void ratingOutOfRange(int rating) {
        EmployeePerformance performance = new EmployeePerformance(100000, 80, rating, 2);
        BonusCalculator calculator = new BonusCalculator();

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }
}
