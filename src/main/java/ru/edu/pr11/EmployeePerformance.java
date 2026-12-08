package ru.edu.pr11;

// Показатели сотрудника: оклад, процент KPI, рейтинг 1–5, стаж в годах. Только данные.
public record EmployeePerformance(double salary, double kpiPercent, int rating, int years) {
}
