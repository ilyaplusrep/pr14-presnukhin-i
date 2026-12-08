package ru.edu.pr11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Общий разбор CSV salary;kpi;rating;years[;expected] для data-driven и интерактивного режимов.
// Некорректная строка даёт FAIL с причиной, а не тихий 0.
public final class BonusCsvProcessor {

    public record Row(int lineNumber, String raw, String expected, Double bonus, String error) {
        public boolean computed() {
            return bonus != null;
        }

        public String actual() {
            return computed() ? String.valueOf(Math.round(bonus * 100) / 100.0) : "FAIL";
        }

        // Пустой expected — строка без ожидания (например, добавленная на защите), считается совпавшей
        public boolean matchesExpected() {
            if (expected.isEmpty()) {
                return true;
            }
            if (expected.equals("FAIL")) {
                return !computed();
            }
            return computed() && Math.abs(bonus - Double.parseDouble(expected)) < 0.01;
        }

        @Override
        public String toString() {
            return "строка " + lineNumber + " (" + raw + "): " + (computed() ? "премия " + actual() : "FAIL " + error);
        }
    }

    private BonusCsvProcessor() {
    }

    public static List<Row> process(Path file, BonusCalculator calculator) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("файл не найден: " + file);
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Row> rows = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {          // строка 0 — заголовок salary;kpi;rating;years
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int hash = line.indexOf('#');
            String row = (hash >= 0 ? line.substring(0, hash) : line).strip();
            String[] f = row.split(";", -1);
            String expected = f.length == 5 ? f[4].strip() : "";
            if (f.length != 4 && f.length != 5) {
                rows.add(new Row(i + 1, row, expected, null, "ожидается salary;kpi;rating;years, полей " + f.length));
                continue;
            }
            try {
                EmployeePerformance p = new EmployeePerformance(
                        Double.parseDouble(f[0].strip()), Double.parseDouble(f[1].strip()),
                        Integer.parseInt(f[2].strip()), Integer.parseInt(f[3].strip()));
                rows.add(new Row(i + 1, row, expected, calculator.calculate(p), null));
            } catch (NumberFormatException e) {
                rows.add(new Row(i + 1, row, expected, null, "не число: " + e.getMessage()));
            } catch (IllegalArgumentException e) {
                rows.add(new Row(i + 1, row, expected, null, e.getMessage()));
            }
        }
        return rows;
    }
}
