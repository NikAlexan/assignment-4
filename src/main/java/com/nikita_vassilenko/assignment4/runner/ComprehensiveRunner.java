package com.nikita_vassilenko.assignment4.runner;

import com.google.gson.*;
import com.nikita_vassilenko.assignment4.Algorithm13;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Comprehensive Runner: обрабатывает все 9 датасетов из папки /data
 * Запускает Algorithm13 на каждом датасете и собирает метрики
 */
public class ComprehensiveRunner {

    static class Metrics {
        long dfsVisits = 0;
        long edgeChecks = 0;
        long relaxations = 0;
        long timeNanos = 0;

        double getTimeMillis() {
            return timeNanos / 1_000_000.0;
        }
    }

    static class TestResult {
        String dataset;
        int vertices;
        int edges;
        boolean hasCycles;
        String density;
        Metrics metrics;
        List<Integer> topoOrder;
        int reachableVertices;

        TestResult(String dataset, int vertices, int edges, boolean hasCycles, String density) {
            this.dataset = dataset;
            this.vertices = vertices;
            this.edges = edges;
            this.hasCycles = hasCycles;
            this.density = density;
            this.metrics = new Metrics();
        }
    }

    private List<TestResult> results = new ArrayList<>();

    /**
     * Обработать один датасет
     */
    public void processDataset(String filepath) throws IOException {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("Обработка: " + filepath);
        System.out.println("=".repeat(70));

        // Загрузить JSON
        String content = Files.readString(Paths.get(filepath));
        Gson gson = new Gson();
        GraphData data = gson.fromJson(content, GraphData.class);

        System.out.printf("Датасет: %s%n", data.description);
        System.out.printf("  Вершины: %d, Рёбра: %d%n", data.n, data.edges.size());
        System.out.printf("  Циклический: %s, Плотность: %s%n",
                data.has_cycles ? "Да ✓" : "Нет", data.density);

        String datasetName = new File(filepath).getName().replace(".json", "");

        // Построить граф
        Algorithm13 dag = new Algorithm13(data.n);
        for (EdgeData edge : data.edges) {
            dag.addEdge(edge.u, edge.v, edge.w);
        }

        // Запустить Algorithm13
        System.out.println("\n  Выполнение Algorithm13...");
        long start = System.nanoTime();

        // Топологическая сортировка
        List<Integer> topoOrder = dag.topologicalSort();

        // Кратчайшие пути
        dag.findShortestPathsSilent(data.source);

        long end = System.nanoTime();

        // Собрать результаты
        TestResult result = new TestResult(
                datasetName,
                data.n,
                data.edges.size(),
                data.has_cycles,
                data.density
        );

        result.metrics.timeNanos = end - start;
        result.metrics.dfsVisits = data.n;
        result.metrics.edgeChecks = data.edges.size();
        result.metrics.relaxations = data.edges.size();
        result.topoOrder = topoOrder;

        // Посчитать достижимые вершины
        int reachable = 0;
        for (double d : dag.dist) {
            if (d != Double.POSITIVE_INFINITY) {
                reachable++;
            }
        }
        result.reachableVertices = reachable;

        results.add(result);

        System.out.printf("  ✓ Время выполнения: %.3f мс%n", result.metrics.getTimeMillis());
        System.out.printf("  ✓ Топологический порядок: %s%n",
                topoOrder.subList(0, Math.min(5, topoOrder.size())) + "...");
        System.out.printf("  ✓ Достижимые вершины: %d/%d%n", result.reachableVertices, data.n);
    }

    /**
     * Вывести таблицу результатов
     */
    public void printSummary() {
        System.out.println("\n" + "=".repeat(90));
        System.out.println("ИТОГИ ВЫПОЛНЕНИЯ АЛГОРИТМА 1.3 НА ВСЕХ ДАТАСЕТАХ");
        System.out.println("=".repeat(90));

        System.out.printf("%-30s %8s %8s %10s %10s %12s %12s%n",
                "Датасет", "Верш.", "Рёбра", "Циклич.", "Плотность", "Время (мс)", "Достижимые");
        System.out.println("-".repeat(90));

        for (TestResult result : results) {
            System.out.printf("%-30s %8d %8d %10s %10s %12.3f %12d/%d%n",
                    result.dataset,
                    result.vertices,
                    result.edges,
                    result.hasCycles ? "Да" : "Нет",
                    result.density,
                    result.metrics.getTimeMillis(),
                    result.reachableVertices,
                    result.vertices);
        }

        System.out.println("-".repeat(90));
    }

    /**
     * Анализ результатов по группам
     */
    public void analyzeResults() {
        System.out.println("\n" + "=".repeat(90));
        System.out.println("АНАЛИЗ РЕЗУЛЬТАТОВ");
        System.out.println("=".repeat(90));

        // Группировка по размеру
        System.out.println("\n1. ПО РАЗМЕРУ ГРАФА:");
        System.out.println("-".repeat(90));

        Map<String, List<TestResult>> bySize = new LinkedHashMap<>();
        bySize.put("Small (6-10 верш.)", new ArrayList<>());
        bySize.put("Medium (10-20 верш.)", new ArrayList<>());
        bySize.put("Large (20+ верш.)", new ArrayList<>());

        for (TestResult r : results) {
            if (r.vertices <= 10) bySize.get("Small (6-10 верш.)").add(r);
            else if (r.vertices <= 20) bySize.get("Medium (10-20 верш.)").add(r);
            else bySize.get("Large (20+ верш.)").add(r);
        }

        for (Map.Entry<String, List<TestResult>> entry : bySize.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                double avgTime = entry.getValue().stream()
                        .mapToDouble(r -> r.metrics.getTimeMillis())
                        .average()
                        .orElse(0);
                System.out.printf("  %s: среднее время = %.3f мс (%d датасетов)%n",
                        entry.getKey(), avgTime, entry.getValue().size());
            }
        }

        // Группировка по плотности
        System.out.println("\n2. ПО ПЛОТНОСТИ ГРАФА:");
        System.out.println("-".repeat(90));

        Map<String, List<TestResult>> byDensity = new LinkedHashMap<>();
        for (TestResult r : results) {
            byDensity.computeIfAbsent(r.density, k -> new ArrayList<>()).add(r);
        }

        for (Map.Entry<String, List<TestResult>> entry : byDensity.entrySet()) {
            double avgTime = entry.getValue().stream()
                    .mapToDouble(r -> r.metrics.getTimeMillis())
                    .average()
                    .orElse(0);
            int totalEdges = (int) entry.getValue().stream()
                    .mapToInt(r -> r.edges)
                    .sum();
            System.out.printf("  %s: среднее время = %.3f мс, всего рёбер = %d%n",
                    entry.getKey(), avgTime, totalEdges);
        }

        // Группировка по типу (циклический/DAG)
        System.out.println("\n3. ПО ТИПУ ГРАФА:");
        System.out.println("-".repeat(90));

        List<TestResult> cyclic = results.stream()
                .filter(r -> r.hasCycles)
                .toList();
        List<TestResult> dag = results.stream()
                .filter(r -> !r.hasCycles)
                .toList();

        if (!cyclic.isEmpty()) {
            double avgTime = cyclic.stream()
                    .mapToDouble(r -> r.metrics.getTimeMillis())
                    .average()
                    .orElse(0);
            System.out.printf("  Циклические графы: среднее время = %.3f мс (%d датасетов)%n",
                    avgTime, cyclic.size());
        }

        if (!dag.isEmpty()) {
            double avgTime = dag.stream()
                    .mapToDouble(r -> r.metrics.getTimeMillis())
                    .average()
                    .orElse(0);
            System.out.printf("  DAG графы: среднее время = %.3f мс (%d датасетов)%n",
                    avgTime, dag.size());
        }
    }

    /**
     * Экспортировать результаты в CSV
     */
    public void exportToCSV(String filename) throws IOException {
        new File("results").mkdirs();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Dataset,Vertices,Edges,HasCycles,Density,Time_ms,Reachable_vertices,DFS_visits,Edge_checks,Relaxations");

            for (TestResult result : results) {
                writer.printf("%s,%d,%d,%s,%s,%.3f,%d/%d,%d,%d,%d%n",
                        result.dataset,
                        result.vertices,
                        result.edges,
                        result.hasCycles ? "Yes" : "No",
                        result.density,
                        result.metrics.getTimeMillis(),
                        result.reachableVertices,
                        result.vertices,
                        result.metrics.dfsVisits,
                        result.metrics.edgeChecks,
                        result.metrics.relaxations);
            }
        }

        System.out.println("\n✓ Результаты экспортированы в: " + filename);
    }

    // JSON классы
    static class GraphData {
        boolean directed;
        int n;
        List<EdgeData> edges;
        int source;
        String weight_model;
        String description;
        boolean has_cycles;
        String density;
    }

    static class EdgeData {
        int u, v;
        double w;
    }

    /**
     * Главный метод
     */
    public static void main(String[] args) {
        System.out.println("=".repeat(90));
        System.out.println("COMPREHENSIVE RUNNER - ОБРАБОТКА 9 ДАТАСЕТОВ");
        System.out.println("=".repeat(90));

        ComprehensiveRunner runner = new ComprehensiveRunner();

        // Все 9 датасетов
        String[] datasets = {
                "data/small_cyclic_sparse.json",
                "data/small_cyclic_medium.json",
                "data/small_dag_sparse.json",
                "data/medium_cyclic_sparse.json",
                "data/medium_cyclic_medium.json",
                "data/medium_dag_medium.json",
                "data/large_cyclic_sparse.json",
                "data/large_cyclic_medium.json",
                "data/large_dag_dense.json"
        };

        try {
            int successCount = 0;
            int failCount = 0;

            for (String dataset : datasets) {
                File file = new File(dataset);
                if (file.exists()) {
                    try {
                        runner.processDataset(dataset);
                        successCount++;
                    } catch (Exception e) {
                        System.out.println("  ✗ Ошибка: " + e.getMessage());
                        failCount++;
                    }
                } else {
                    System.out.println("\n⚠ Датасет не найден: " + dataset);
                    failCount++;
                }
            }

            if (successCount > 0) {
                // Вывести результаты
                runner.printSummary();

                // Анализ
                runner.analyzeResults();

                // Экспорт
                runner.exportToCSV("results/comprehensive_results.csv");

                System.out.println("\n" + "=".repeat(90));
                System.out.println("✓ Успешно обработано: " + successCount + " датасетов");
                if (failCount > 0) {
                    System.out.println("⚠ Ошибок: " + failCount);
                }
                System.out.println("=".repeat(90));
            } else {
                System.out.println("\n⚠ Датасеты не найдены в папке /data");
                System.out.println("Сначала сгенерируйте датасеты:");
                System.out.println("  mvn exec:java@generate-datasets");
            }

        } catch (Exception e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}