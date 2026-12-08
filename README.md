# Практическая работа №14: модульное тестирование с JUnit 5 и Maven

Преснухин Илья, ЭФБО-12-25, вариант 16.

Калькулятор премии `BonusCalculator` по показателям сотрудника (зарплата, KPI, рейтинг, стаж) и набор
тестов JUnit 5, которыми найдены и исправлены пять дефектов стартового кода. Решения по варианту и
ответы на вопросы — в [DECISIONS.md](DECISIONS.md), отчёт — [REPORT.docx](REPORT.docx).

Пакет `ru.edu.pr11` и artifactId `pr11-bonus-testing` сохранены из стартового проекта.

| Правило | Где в коде / тесты |
|---|---|
| R1 композиция: 0.15 (KPI ≥ 80) / 0.05, +0.05 за рейтинг 5, +0.02 за стаж > 5 | `calculate`; `rateCompositionTest`, `addCompositionTest` |
| R2 некорректные данные → `IllegalArgumentException` | `calculate`, строки 8–11; `negative*/…MustBeRejected` |
| R3 граница KPI 80.00 включительно | `kpiPercent() >= 80`; `boundaryAtEightyPercent`, `kpiBoundaryParameterized` |
| R4 тесты независимы | нет общего состояния; `testOrderIndependenceTest` |
| R5 один дефект — один тест | по методу на каждый дефект 1–5 |
| Вариант 16, А: премия не более 50000 | `MAX_BONUS`, `Math.min`; `bonusIsCappedAt50000`, `capBoundary` |
| Вариант 16, Б: метод-проверка | `addCompositionTest()` |

Исправленные дефекты: 1) `salary < 0` возвращал 0; 2) `> 80` вместо `>= 80`; 3) не проверялся рейтинг 1–5;
4) не проверялся стаж ≥ 0; 5) не проверялся KPI 0–100. На исходном коде `BonusCalculatorTest`: 27 запусков,
21 падение; на исправленном — 27/27.

## Структура

```
pom.xml                           JUnit Jupiter 5.13.4 (scope test), maven-surefire-plugin 3.5.4, Java 21
src/main/java/ru/edu/pr11/
  EmployeePerformance.java        record (salary, kpiPercent, rating, years)
  BonusCalculator.java            calculate + вариант 16
  BonusCsvProcessor.java          разбор CSV для data-driven и интерактивного режима
  SelfCheck.java                  28 unit-проверок без JUnit + data/sample.csv + ввод пути (-i)
src/test/java/ru/edu/pr11/
  BonusCalculatorTest.java        основной набор: 16 методов, 27 запусков
data/sample.csv                   salary;kpi;rating;years;expected
diagrams/                         activity.dot/.png, class.dot/.png
```

## Запуск тестов

Нужны JDK 21+ и Maven 3.9+ (или IntelliJ IDEA — Maven в неё встроен).

```
mvn test                                   # все тесты, 27 запусков
mvn test -Dtest=BonusCalculatorTest        # только основной набор
```

Отчёты surefire — в `target/surefire-reports`. В IDEA: File → Open → `pom.xml` → Open as Project,
затем зелёная стрелка у класса или метода теста.

SelfCheck без Maven:
```
run_selfcheck.bat     |  ./run_selfcheck.sh        # проверки + data/sample.csv
run_interactive.bat   |  ./run_selfcheck.sh -i     # затем путь к CSV с клавиатуры
```

`expected` в sample.csv — ожидаемая премия или `FAIL` (ожидается исключение). Строка без `expected`
просто рассчитывается. `#` — комментарий, в том числе в конце строки.
