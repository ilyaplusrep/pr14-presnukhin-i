package ru.edu.pr11.defense;

import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.BonusCsvProcessor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

// Пункт 19. Интерактивный ввод: путь к файлу читается из System.in через Scanner.nextLine().
// Введённая строка превращается в Path.of(path) и передаётся в тот же BonusCsvProcessor, что и data-driven режим.
// Неверный путь — понятное сообщение «файл не найден» и повторный запрос, программа не падает.
public class Item19_InteractiveDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, System.console() != null ? System.console().charset() : StandardCharsets.UTF_8);
        System.out.println("Пункт 19. Интерактивный режим");
        while (true) {
            System.out.print("Введите путь к CSV-файлу (например data/sample.csv; пусто — выход): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String path = scanner.nextLine().strip();
            if (path.isEmpty()) {
                return;
            }
            try {
                for (BonusCsvProcessor.Row r : BonusCsvProcessor.process(Path.of(path), new BonusCalculator())) {
                    System.out.println("  " + r);
                }
                System.out.println("ИТОГ: OK — файл " + path + " обработан");
            } catch (IOException e) {
                System.out.println("  Ошибка: " + e.getMessage() + " — попробуйте другой путь");
            }
        }
    }
}
