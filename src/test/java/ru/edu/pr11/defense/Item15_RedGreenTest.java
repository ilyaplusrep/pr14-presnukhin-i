package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.edu.pr11.BonusCalculator;
import ru.edu.pr11.EmployeePerformance;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Пункт 15. Цикл test-first на границе KPI 80.00.
// run_item.bat 15 делает всё сам:
//   Red   — временно меняет в BonusCalculator  p.kpiPercent() >= 80  на  > 80, тест падает: expected 15000, was 5000;
//   Green — возвращает >= 80, тест проходит;
//   Refactor — проверить, что в calculate нет дублирующих условий (одна строка выбора ставки).
// Вручную: поменять оператор в BonusCalculator.java, запустить этот класс, вернуть оператор, запустить снова.
// На Activity-диаграмме: «Написать тест» → «Тест падает ожидаемо? да» → «Исправить минимальный участок» → «Все зелёные».
@DisplayName("Пункт 15: Red → Green на границе KPI 80.00")
class Item15_RedGreenTest {

    @Test
    @DisplayName("KPI 80.00 → 15000 (красный при > 80, зелёный при >= 80)")
    void kpiEightyGetsHighRate() {
        EmployeePerformance performance = new EmployeePerformance(100000, 80.00, 4, 2);
        BonusCalculator calculator = new BonusCalculator();

        assertEquals(15000, calculator.calculate(performance), 0.01);
    }
}
