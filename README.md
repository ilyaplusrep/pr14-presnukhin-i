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
  defense/Item01…Item20           по файлу на каждый пункт таблицы защиты 8.2
data/sample.csv                   salary;kpi;rating;years;expected
diagrams/                         activity.dot/.png, class.dot/.png
```

## Запуск тестов

Нужны JDK 21+ и Maven 3.9+ (или IntelliJ IDEA — Maven в неё встроен).

```
mvn test                                   # все тесты: BonusCalculatorTest + defense, 66 запусков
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

## Пункты защиты (таблица 8.2)

Каждый файл в `src/test/java/ru/edu/pr11/defense` самостоятелен: ненужные можно удалить, остальное
соберётся. Запуск: `run_item.bat N` / `./run_item.sh N` (или стрелка в IDEA).

| № | Файл | Что показывает |
|---|---|---|
| 1 | Item01_FirstTest | первый тест: (100000, 80, 4, 2) → 15000 |
| 2 | Item02_CompositionTest | R1: (100000, 80, 5, 6) → 22000 |
| 3 | Item03_RatingInfluenceTest | рейтинг 4 → 15000, 5 → 20000 |
| 4 | Item04_YearsInfluenceTest | стаж 5 → 15000, 6 → 17000 |
| 5 | Item05_KpiBoundaryParameterizedTest | `@ParameterizedTest` + `@CsvSource` на границе 80 |
| 6 | Item06_NegativeSalaryTest | `assertThrows` для зарплаты −1 |
| 7 | Item07_KpiRangeParameterizedTest | KPI −1 и 101 |
| 8 | Item08_RatingRangeParameterizedTest | рейтинг 0 и 6 |
| 9 | Item09_YearsTest | стаж −1 → исключение, 0 → 15000 |
| 10 | Item10_ValidBoundariesTest | допустимые границы не дают исключения |
| 11 | Item11_ExceptionObjectTest | объект исключения из `assertThrows` |
| 12 | Item12_IndependenceTest | независимость тестов (R4) |
| 13 | Item13_SeparateDefectsTest | один дефект — один метод (R5) |
| 14 | Item14_RelatedAssertionsTest | связанные утверждения в одном тесте |
| 15 | Item15_RedGreenTest | Red → Green: `run_item.bat 15` ломает `>= 80` и возвращает обратно |
| 16 | Item16_RulesCoverageTest | `@Nested` по правилам R1–R5 |
| 17 | Item17_MavenSetupTest | pom.xml: junit-jupiter, scope test, surefire; `run_item.bat 17` = `mvn test` |
| 18 | Item18_CsvDemo | расчёт по sample.csv, строка без expected (main) |
| 19 | Item19_InteractiveDemo | путь к CSV через `Scanner` (main) |
| 20 | Item20_MiniSelfCheck | проверка без JUnit: `Math.abs(a − e) < 0.01` (main) |
