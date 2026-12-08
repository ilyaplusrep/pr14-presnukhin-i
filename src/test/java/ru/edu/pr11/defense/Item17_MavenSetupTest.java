package ru.edu.pr11.defense;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Пункт 17. Maven и JUnit. pom.xml описывает проект (groupId ru.edu, artifactId pr11-bonus-testing, версия),
// зависимость junit-jupiter со scope test (доступна только src/test/java) и плагин maven-surefire-plugin,
// который на фазе test находит классы *Test и запускает их. mvn test = compile → test-compile → test.
// Отчёты: target/surefire-reports/*.txt и TEST-*.xml (Tests run / Failures / Errors / Skipped).
// BUILD SUCCESS — итог всей сборки: все фазы прошли и ни один тест не упал; Failures — отдельные упавшие методы.
// run_item.bat 17 запускает полный mvn test и показывает содержимое target/surefire-reports.
@DisplayName("Пункт 17: настройка Maven для JUnit 5")
class Item17_MavenSetupTest {

    @Test
    @DisplayName("pom.xml содержит junit-jupiter со scope test и surefire")
    void pomHasJUnitAndSurefire() throws IOException {
        String pom = Files.readString(Path.of("pom.xml"));

        assertTrue(pom.contains("<artifactId>junit-jupiter</artifactId>"), "нет зависимости junit-jupiter");
        assertTrue(pom.contains("<scope>test</scope>"), "зависимость должна быть scope test");
        assertTrue(pom.contains("<artifactId>maven-surefire-plugin</artifactId>"), "нет плагина surefire");
    }
}
