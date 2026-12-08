package ru.edu.pr11;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

// Исполняемая спецификация BonusCalculator. Каждый тест сам создаёт BonusCalculator и EmployeePerformance (R4),
// каждый самостоятельный дефект воспроизводится отдельным методом (R5). Схема Arrange – Act – Assert.
@DisplayName("BonusCalculator: правила R1–R5 и вариант 16")
class BonusCalculatorTest {
    private static final double DELTA = 0.01;

    // ---------- R1: состав премии ----------

    @Test
    @DisplayName("R1: типовой случай 100000, 80, 4, 2 → 15000")
    void typicalBonusAtKpi80() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, 2);

        double bonus = calculator.calculate(performance);

        assertEquals(15000, bonus, DELTA);
    }

    @Test
    @DisplayName("R1: базовый 0.15 + рейтинг 0.05 + стаж 0.02 → 22000")
    void rateCompositionTest() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 5, 6);

        assertEquals(22000, calculator.calculate(performance), DELTA);
    }

    @Test
    @DisplayName("R1: рейтинг 5 добавляет 5000 к 15000 (меняется только рейтинг)")
    void ratingFiveAddsBonus() {
        BonusCalculator calculator = new BonusCalculator();
        double rating4 = calculator.calculate(new EmployeePerformance(100000, 80, 4, 2));
        double rating5 = calculator.calculate(new EmployeePerformance(100000, 80, 5, 2));

        assertEquals(15000, rating4, DELTA);
        assertEquals(20000, rating5, DELTA);
        assertEquals(5000, rating5 - rating4, DELTA);
    }

    @Test
    @DisplayName("R1, граница: стаж 5 — без надбавки, 6 — +2000")
    void yearsBonusStartsAfterFiveYears() {
        BonusCalculator calculator = new BonusCalculator();
        double years5 = calculator.calculate(new EmployeePerformance(100000, 80, 4, 5));
        double years6 = calculator.calculate(new EmployeePerformance(100000, 80, 4, 6));

        assertEquals(15000, years5, DELTA);
        assertEquals(17000, years6, DELTA);
        assertEquals(2000, years6 - years5, DELTA);
    }

    // ---------- R3: граница KPI (дефект 2: было > 80) ----------

    @Test
    @DisplayName("R3, граница, дефект 2: KPI 79.99 → 5000, KPI 80.00 → 15000")
    void boundaryAtEightyPercent() {
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(5000, calculator.calculate(new EmployeePerformance(100000, 79.99, 4, 2)), DELTA);
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80.00, 4, 2)), DELTA);
    }

    @ParameterizedTest(name = "KPI {1} → {4}")
    @DisplayName("R3, параметризованный: KPI вокруг границы 80")
    @CsvSource({
            "100000, 79.99, 4, 2, 5000",
            "100000, 80.00, 4, 2, 15000",
            "100000, 80.01, 4, 2, 15000",
            "100000, 100,   4, 2, 15000"
    })
    void kpiBoundaryParameterized(double salary, double kpi, int rating, int years, double expected) {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(salary, kpi, rating, years);

        assertEquals(expected, calculator.calculate(performance), DELTA);
    }

    // ---------- R2: отклонение некорректных данных, по тесту на дефект (R5) ----------

    @Test
    @DisplayName("R2, дефект 1: salary −1 → IllegalArgumentException (было return 0)")
    void negativeSalaryMustBeRejected() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(-1, 80, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    @DisplayName("R2, дефект 5: KPI −1 → IllegalArgumentException, объект исключения получен")
    void negativeKpiMustBeRejected() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, -1, 4, 2);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
        assertNotNull(exception);
    }

    @Test
    @DisplayName("R2, дефект 5: KPI 101 → IllegalArgumentException")
    void kpiAbove100MustBeRejected() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 101, 4, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @ParameterizedTest(name = "rating {0} → IllegalArgumentException")
    @DisplayName("R2, дефект 3: рейтинг вне 1–5")
    @CsvSource({"0", "6"})
    void ratingOutOfRangeMustBeRejected(int rating) {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 80, rating, 2);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    @Test
    @DisplayName("R2, дефект 4: стаж −1 → IllegalArgumentException")
    void negativeYearsMustBeRejected() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, -1);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }

    // ---------- R2: допустимые границы не отклоняются ----------

    @ParameterizedTest(name = "{5}: {0}, {1}, {2}, {3} → {4}")
    @DisplayName("R2, граница: допустимые крайние значения считаются, а не отклоняются")
    @CsvSource({
            "0,      80,  4, 2, 0,     salary = 0",
            "100000, 0,   4, 2, 5000,  KPI = 0",
            "100000, 100, 4, 2, 15000, KPI = 100",
            "100000, 80,  1, 2, 15000, rating = 1",
            "100000, 80,  5, 2, 20000, rating = 5",
            "100000, 80,  4, 0, 15000, years = 0"
    })
    void validBoundaryValues(double salary, double kpi, int rating, int years, double expected, String label) {
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(expected, calculator.calculate(new EmployeePerformance(salary, kpi, rating, years)), DELTA);
    }

    // ---------- R4: независимость ----------

    @Test
    @DisplayName("R4: тест готовит данные сам и даёт 15000 при любом порядке запуска")
    void testOrderIndependenceTest() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(100000, 80, 4, 2);

        double first = calculator.calculate(performance);
        calculator.calculate(new EmployeePerformance(300000, 100, 5, 10));   // другой расчёт между вызовами
        double second = calculator.calculate(performance);

        assertEquals(15000, first, DELTA);
        assertEquals(first, second, DELTA);
    }

    // ---------- Вариант 16, часть А: премия не более 50000 ----------

    @Test
    @DisplayName("Вариант 16 А: 300000 × 0.22 = 66000 → ограничено 50000")
    void bonusIsCappedAt50000() {
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(50000, calculator.calculate(new EmployeePerformance(300000, 80, 5, 6)), DELTA);
    }

    @ParameterizedTest(name = "{0} × коэффициент → {4}")
    @DisplayName("Вариант 16 А, граница потолка: ниже, ровно, выше 50000")
    @CsvSource({
            "200000, 80, 5, 6, 44000",
            "250000, 80, 5, 2, 50000",
            "250001, 80, 5, 2, 50000"
    })
    void capBoundary(double salary, double kpi, int rating, int years, double expected) {
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(expected, calculator.calculate(new EmployeePerformance(salary, kpi, rating, years)), DELTA);
    }

    // ---------- Вариант 16, часть Б: метод-проверка композиции коэффициентов (R1) ----------

    @Test
    @DisplayName("Вариант 16 Б: addCompositionTest — все сочетания надбавок складываются")
    void addCompositionTest() {
        BonusCalculator calculator = new BonusCalculator();
        double base = calculator.calculate(new EmployeePerformance(100000, 80, 4, 2));
        double withRating = calculator.calculate(new EmployeePerformance(100000, 80, 5, 2));
        double withYears = calculator.calculate(new EmployeePerformance(100000, 80, 4, 6));
        double withBoth = calculator.calculate(new EmployeePerformance(100000, 80, 5, 6));
        double lowKpiBoth = calculator.calculate(new EmployeePerformance(100000, 70, 5, 6));

        assertAll("B = S · (K + R + Y)",
                () -> assertEquals(15000, base, DELTA, "K = 0.15"),
                () -> assertEquals(20000, withRating, DELTA, "K + R = 0.20"),
                () -> assertEquals(17000, withYears, DELTA, "K + Y = 0.17"),
                () -> assertEquals(22000, withBoth, DELTA, "K + R + Y = 0.22"),
                () -> assertEquals(12000, lowKpiBoth, DELTA, "0.05 + R + Y = 0.12"),
                () -> assertEquals(withBoth - base, (withRating - base) + (withYears - base), DELTA,
                        "надбавки независимы и складываются"),
                () -> assertEquals(50000, calculator.calculate(new EmployeePerformance(400000, 80, 5, 6)), DELTA,
                        "композиция 88000 ограничена потолком части А"));
    }
}
