package ru.edu.pr11;

public class BonusCalculator {
    static final double MAX_BONUS = 50_000;   // вариант 16, часть А: премия не более 50000

    public double calculate(EmployeePerformance p) {
        // Дефекты найдены тестами и исправлены точечно (номер дефекта — тест в BonusCalculatorTest)
        if (p.salary() < 0) throw new IllegalArgumentException("salary must be >= 0");                    // дефект 1: было return 0
        if (p.kpiPercent() < 0 || p.kpiPercent() > 100) throw new IllegalArgumentException("kpiPercent must be in [0, 100]"); // дефект 5
        if (p.rating() < 1 || p.rating() > 5) throw new IllegalArgumentException("rating must be in [1, 5]");   // дефект 3
        if (p.years() < 0) throw new IllegalArgumentException("years must be >= 0");                       // дефект 4
        double rate = p.kpiPercent() >= 80 ? 0.15 : 0.05;                                                   // дефект 2: было > 80
        if (p.rating() == 5) rate += 0.05;
        if (p.years() > 5) rate += 0.02;
        return Math.min(p.salary() * rate, MAX_BONUS);                                                      // вариант 16, А
    }
}
