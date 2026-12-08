package ru.edu.pr11.defense;

import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

// Пункт 20. Самостоятельная проверка без JUnit — в точности по заданию:
//   1) EmployeePerformance(100000, 80, 5, 6) → calculate() → сравнение с 22000 через Math.abs(actual - expected) < 0.01
//      (double нельзя сравнивать через ==: в этом же калькуляторе 100000 × (0.05 + 0.02) = 7000.000000000001);
//   2) отрицательный KPI → ожидаем IllegalArgumentException в try-catch;
//   PASS печатается, только если обе проверки успешны, иначе FAIL.
// Отличие от JUnit: нет фреймворка, отчётов и изоляции тестов — всё вручную в main. Полная версия — SelfCheck.
public class Item20_MiniSelfCheck {
    public static void main(String[] args) {
        BonusCalculator calculator = new BonusCalculator();

        EmployeePerformance full = new EmployeePerformance(100000, 80, 5, 6);
        double actual = calculator.calculate(full);
        double expected = 22000;
        boolean firstOk = Math.abs(actual - expected) < 0.01;
        System.out.println("Проверка 1: calculate(100000, 80, 5, 6) = " + actual + ", ожидалось " + expected + " → " + firstOk);

        boolean secondOk;
        EmployeePerformance invalid = new EmployeePerformance(100000, -5, 4, 2);
        try {
            calculator.calculate(invalid);
            secondOk = false;
            System.out.println("Проверка 2: KPI −5 — исключения нет → false");
        } catch (IllegalArgumentException e) {
            secondOk = true;
            System.out.println("Проверка 2: KPI −5 → IllegalArgumentException: " + e.getMessage() + " → true");
        }

        System.out.println(firstOk && secondOk ? "PASS" : "FAIL");
    }
}
