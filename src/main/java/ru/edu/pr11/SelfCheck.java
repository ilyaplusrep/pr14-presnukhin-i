package ru.edu.pr11;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

// Проверка без Maven и JUnit: javac + java ru.edu.pr11.SelfCheck. Те же правила, что в BonusCalculatorTest.
public class SelfCheck {
    static final String DATA_FILE = "data/sample.csv";
    private static final double EPS = 0.01;

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        runUnitChecks();
        System.out.println("Unit: " + passed + "/" + (passed + failed) + " passed");

        int passedBefore = passed;
        int failedBefore = failed;
        runDataChecks(Path.of(DATA_FILE));
        int dataPassed = passed - passedBefore;
        System.out.println("Data-driven: " + dataPassed + "/" + (dataPassed + failed - failedBefore) + " passed");

        if (args.length > 0 && (args[0].equals("-i") || args[0].equals("--interactive"))) {
            runInteractive();
        }
    }

    private static double bonus(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    // ---------- Режим 1: 18 базовых проверок (раздел 5.5) + вариант 16 ----------

    private static void runUnitChecks() {
        EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
        check("1 EmployeePerformance: record создан, salary/kpiPercent/rating/years возвращают значения",
                p.salary() == 100000 && p.kpiPercent() == 80 && p.rating() == 4 && p.years() == 2, p.toString());

        expectBonus("2 calculate: типовой случай 100000, 80, 4, 2 → 15000 (× 0.15)", 15000, () -> bonus(100000, 80, 4, 2));
        expectBonus("3 calculate: kpi = 79.99 → базовый 0.05 → 5000", 5000, () -> bonus(100000, 79.99, 4, 2));
        expectBonus("4 calculate: kpi = 80.00 → повышенный 0.15 → 15000 (R3, дефект 2)", 15000, () -> bonus(100000, 80.00, 4, 2));
        expectBonus("5 calculate: rating = 5 → надбавка 0.05 → 20000", 20000, () -> bonus(100000, 80, 5, 2));
        expectBonus("6 calculate: years = 6 → надбавка 0.02 → 17000", 17000, () -> bonus(100000, 80, 4, 6));
        expectBonus("7 calculate: полный набор kpi 80, rating 5, years 6 → 22000", 22000, () -> bonus(100000, 80, 5, 6));
        expectThrows("8 calculate: salary = −1 → IllegalArgumentException (R2, дефект 1)", () -> bonus(-1, 80, 4, 2), "salary");
        expectThrows("9 calculate: kpi = −1 → IllegalArgumentException (R2)", () -> bonus(100000, -1, 4, 2), "kpiPercent");
        expectThrows("10 calculate: rating = 0 → IllegalArgumentException (дефект 3)", () -> bonus(100000, 80, 0, 2), "rating");
        expectThrows("11 calculate: rating = 6 → IllegalArgumentException (дефект 3)", () -> bonus(100000, 80, 6, 2), "rating");
        expectThrows("12 calculate: years = −1 → IllegalArgumentException (R2, дефект 4)", () -> bonus(100000, 80, 4, -1), "years");
        expectBonus("13 calculate: salary = 0 → успех, премия 0", 0, () -> bonus(0, 80, 4, 2));

        // 14: R4 — каждая проверка создаёт свои объекты; порядок вызовов не влияет на результат
        double a1 = bonus(100000, 80, 4, 2);
        double b1 = bonus(100000, 70, 5, 6);
        double b2 = bonus(100000, 70, 5, 6);
        double a2 = bonus(100000, 80, 4, 2);
        check("14 Независимость (R4): прямой и обратный порядок вызовов дают одни и те же значения",
                Math.abs(a1 - a2) < EPS && Math.abs(b1 - b2) < EPS, a1 + "/" + a2 + ", " + b1 + "/" + b2);

        // 15: R5 — каждый дефект воспроизводится отдельной проверкой, первая же ошибка не скрывает остальные
        String[] defects = {"salary", "kpiPercent", "rating", "years"};
        double[][] inputs = {{-1, 80, 4, 2}, {100000, 101, 4, 2}, {100000, 80, 7, 2}, {100000, 80, 4, -3}};
        int caught = 0;
        for (int i = 0; i < defects.length; i++) {
            double[] in = inputs[i];
            try {
                bonus(in[0], in[1], (int) in[2], (int) in[3]);
            } catch (IllegalArgumentException e) {
                caught += e.getMessage().startsWith(defects[i]) ? 1 : 0;
            }
        }
        check("15 Один дефект = одна проверка (R5): 4 отдельных отказа с полем в сообщении", caught == 4, caught + "/4");

        // 16: параметризованная граница KPI — один код проверки, несколько наборов данных
        double[][] kpiCases = {{79.99, 5000}, {80.00, 15000}, {80.01, 15000}, {100, 15000}, {0, 5000}};
        int kpiOk = 0;
        for (double[] c : kpiCases) {
            kpiOk += Math.abs(bonus(100000, c[0], 4, 2) - c[1]) < EPS ? 1 : 0;
        }
        check("16 Параметризованная граница KPI: 79.99/80.00/80.01/100/0 → 5000/15000/15000/15000/5000",
                kpiOk == kpiCases.length, kpiOk + "/" + kpiCases.length);

        // 17: аналог assertThrows — исключение брошено и возвращён его объект
        IllegalArgumentException ex = null;
        try {
            bonus(100000, 101, 4, 2);
        } catch (IllegalArgumentException e) {
            ex = e;
        }
        check("17 assertThrows-аналог: kpi = 101 → объект IllegalArgumentException получен", ex != null, "null");

        expectBonus("18 Композиция (R1): 100000 × (0.05 + 0.05 + 0.02) при kpi 70, rating 5, years 6 → 12000",
                12000, () -> bonus(100000, 70, 5, 6));

        // Дополнительные
        expectBonus("доп: years = 5 → без надбавки (граница years > 5) → 15000", 15000, () -> bonus(100000, 80, 4, 5));
        expectBonus("доп: kpi = 100 и rating = 1 — допустимые границы → 15000", 15000, () -> bonus(100000, 100, 1, 2));
        expectThrows("доп: kpi = 101 → IllegalArgumentException", () -> bonus(100000, 101, 4, 2), "kpiPercent");

        // Вариант 16, часть А: потолок премии 50000
        check("А: MAX_BONUS = 50000", BonusCalculator.MAX_BONUS == 50000, String.valueOf(BonusCalculator.MAX_BONUS));
        expectBonus("А: 300000 × 0.22 = 66000 → ограничено 50000", 50000, () -> bonus(300000, 80, 5, 6));
        expectBonus("А: 250000 × 0.20 = 50000 → ровно потолок, без изменений", 50000, () -> bonus(250000, 80, 5, 2));
        expectBonus("А: 200000 × 0.22 = 44000 < 50000 → не ограничивается", 44000, () -> bonus(200000, 80, 5, 6));

        // Вариант 16, часть Б: addCompositionTest — те же наборы, что в одноимённом JUnit-тесте
        double[][] comp = {
                {80, 4, 2, 15000}, {80, 5, 2, 20000}, {80, 4, 6, 17000}, {80, 5, 6, 22000},
                {70, 4, 2, 5000}, {70, 5, 2, 10000}, {70, 4, 6, 7000}, {70, 5, 6, 12000}};
        int compOk = 0;
        for (double[] c : comp) {
            compOk += Math.abs(bonus(100000, c[0], (int) c[1], (int) c[2]) - c[3]) < EPS ? 1 : 0;
        }
        check("Б: композиция — все 8 сочетаний (KPI 70/80) × (rating 4/5) × (years 2/6) складывают коэффициенты",
                compOk == comp.length, compOk + "/" + comp.length);
        check("Б: надбавки независимы — (rating+years) − база = (rating − база) + (years − база)",
                Math.abs((bonus(100000, 80, 5, 6) - bonus(100000, 80, 4, 2))
                        - ((bonus(100000, 80, 5, 2) - bonus(100000, 80, 4, 2)) + (bonus(100000, 80, 4, 6) - bonus(100000, 80, 4, 2)))) < EPS,
                "не аддитивно");
        expectBonus("Б: композиция с потолком — 400000 × 0.22 = 88000 → 50000", 50000, () -> bonus(400000, 80, 5, 6));
    }

    // ---------- Режим 2: data-driven по sample.csv ----------

    static void runDataChecks(Path file) {
        List<BonusCsvProcessor.Row> rows;
        try {
            rows = BonusCsvProcessor.process(file, new BonusCalculator());
        } catch (IOException e) {
            report("data: чтение " + file, false, e.getMessage());
            return;
        }
        int computed = 0;
        for (BonusCsvProcessor.Row r : rows) {
            computed += r.computed() ? 1 : 0;
            report("data " + r, r.matchesExpected(), "ожидалось " + r.expected() + ", получено " + r.actual());
        }
        System.out.println("Итог " + file + ": рассчитано " + computed + ", отклонено " + (rows.size() - computed));
    }

    // ---------- Режим 3: путь к CSV с клавиатуры ----------

    private static void runInteractive() {
        Console console = System.console();
        Charset cs = console != null ? console.charset() : StandardCharsets.UTF_8;
        Scanner scanner = new Scanner(System.in, cs);
        System.out.println();
        System.out.println("Интерактивный режим: тот же BonusCalculator и тот же разбор, что в data-driven.");
        while (true) {
            System.out.print("Введите путь к CSV-файлу (пусто или exit — выход): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String path = scanner.nextLine().strip();
            if (path.isEmpty() || path.equals("exit")) {
                break;
            }
            try {
                for (BonusCsvProcessor.Row r : BonusCsvProcessor.process(Path.of(path), new BonusCalculator())) {
                    System.out.println("  " + r);
                }
            } catch (IOException e) {
                System.out.println("  Ошибка: " + e.getMessage());
            }
        }
    }

    // ---------- Помощники ----------

    private interface Calc {
        double run();
    }

    private static void check(String name, boolean ok, String actual) {
        report(name, ok, "получено " + actual);
    }

    private static void expectBonus(String name, double expected, Calc calc) {
        try {
            double actual = calc.run();
            report(name, Math.abs(actual - expected) < EPS, "ожидалось " + expected + ", получено " + actual);
        } catch (RuntimeException e) {
            report(name, false, "неожиданное исключение " + e);
        }
    }

    private static void expectThrows(String name, Calc calc, String messagePart) {
        try {
            double actual = calc.run();
            report(name, false, "ожидалось IllegalArgumentException, получено число " + actual);
        } catch (IllegalArgumentException e) {
            report(name, e.getMessage().contains(messagePart),
                    "ожидалось сообщение с \"" + messagePart + "\", получено \"" + e.getMessage() + "\"");
        }
    }

    private static void report(String name, boolean ok, String reason) {
        if (ok) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name + ": " + reason);
        }
    }
}
