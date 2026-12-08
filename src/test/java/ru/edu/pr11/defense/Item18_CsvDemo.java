package ru.edu.pr11.defense;

import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.BonusCsvProcessor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

// Пункт 18. Расчёт на данных CSV. Строка «100000;80;4;2» в конце data/sample.csv — без колонки expected.
// Разбор (BonusCsvProcessor.process): заголовок пропускается (цикл с i = 1), split(";", -1),
// поля по позиции: [0] salary и [1] kpi → Double.parseDouble, [2] rating и [3] years → Integer.parseInt,
// затем new EmployeePerformance(...) и calculator.calculate(...). Некорректная строка — FAIL с причиной, не 0.
// Отличие от модульного теста: данные во внешнем файле, их можно менять без перекомпиляции.
public class Item18_CsvDemo {
    public static void main(String[] args) throws IOException {
        List<BonusCsvProcessor.Row> rows = BonusCsvProcessor.process(Path.of("data/sample.csv"), new BonusCalculator());
        System.out.println("Пункт 18. Обработка data/sample.csv");
        boolean found = false;
        int matched = 0;
        for (BonusCsvProcessor.Row r : rows) {
            System.out.println("  " + r + (r.expected().isEmpty() ? "" : "   [expected " + r.expected() + "]"));
            matched += r.matchesExpected() ? 1 : 0;
            if (r.raw().equals("100000;80;4;2")) {
                found = r.computed() && Math.abs(r.bonus() - 15000) < 0.01;
            }
        }
        System.out.println("совпало с expected: " + matched + "/" + rows.size());
        System.out.println(found && matched == rows.size()
                ? "ИТОГ: OK — запись 100000;80;4;2 → 15000, ошибочные строки отклонены с причиной"
                : "ИТОГ: FAIL (проверьте, что в sample.csv есть строка 100000;80;4;2)");
    }
}
