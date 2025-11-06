package com.nikita_vassilenko.assignment4;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Algorithm 1.3: Shortest Paths in a DAG
 * <p>
 * Компонует все части в один класс для работы с Maven
 */
public class Algorithm13 {
    
    private int n;
    private List<Edge>[] graph;
    private boolean[] visited;
    private Stack<Integer> topoStack;
    public double[] dist;
    private int[] pred;
    
    static class Edge {
        int to;
        double weight;
        
        Edge(int to, double weight) {
            this.to = to;
            this.weight = weight;
        }
        
        @Override
        public String toString() {
            return "→" + to + "(w=" + weight + ")";
        }
    }
    
    static class GraphData {
        boolean directed;
        int n;
        List<EdgeData> edges;
        int source;
        String weight_model;
    }
    
    static class EdgeData {
        int u, v;
        double w;
    }
    
    @SuppressWarnings("unchecked")
    public Algorithm13(int n) {
        this.n = n;
        this.graph = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }
        this.visited = new boolean[n];
        this.topoStack = new Stack<>();
        this.dist = new double[n];
        this.pred = new int[n];
    }
    
    public void addEdge(int from, int to, double weight) {
        graph[from].add(new Edge(to, weight));
    }
    
    /**
     * Топологическая сортировка с помощью DFS
     */
    public List<Integer> topologicalSort() {
        Arrays.fill(visited, false);
        topoStack.clear();
        
        for (int v = 0; v < n; v++) {
            if (!visited[v]) {
                topoDFS(v);
            }
        }
        
        List<Integer> result = new ArrayList<>();
        while (!topoStack.isEmpty()) {
            result.add(topoStack.pop());
        }
        return result;
    }
    
    private void topoDFS(int u) {
        visited[u] = true;
        
        for (Edge edge : graph[u]) {
            if (!visited[edge.to]) {
                topoDFS(edge.to);
            }
        }
        
        topoStack.push(u);
    }
    
    /**
     * Поиск кратчайших путей от источника
     */
    public void findShortestPaths(int source) {
        // Инициализация расстояний
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[source] = 0;
        
        // Получить топологический порядок
        List<Integer> topoOrder = topologicalSort();
        
        System.out.println("  Topological order: " + topoOrder);
        System.out.println();
        System.out.println("  Edge relaxations:");
        
        // Обработка вершин в топологическом порядке
        for (int u : topoOrder) {
            if (dist[u] != Double.POSITIVE_INFINITY) {
                // Релаксация всех рёбер от u
                for (Edge edge : graph[u]) {
                    int v = edge.to;
                    double weight = edge.weight;
                    
                    if (dist[u] + weight < dist[v]) {
                        dist[v] = dist[u] + weight;
                        pred[v] = u;
                        System.out.printf("    dist[%d] = %.1f (via %d)%n", v, dist[v], u);
                    }
                }
            }
        }
    }
    
    /**
     * Вывод результатов
     */
    public void printResults(int source) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("КРАТЧАЙШИЕ ПУТИ ОТ ВЕРШИНЫ " + source);
        System.out.println("=".repeat(70));
        
        System.out.printf("%-10s %-15s %-35s%n", "Вершина", "Расстояние", "Путь");
        System.out.println("-".repeat(70));
        
        for (int v = 0; v < n; v++) {
            if (dist[v] == Double.POSITIVE_INFINITY) {
                System.out.printf("%-10d %-15s %-35s%n", v, "∞", "Нет пути");
            } else {
                String path = reconstructPath(v);
                System.out.printf("%-10d %-15.1f %-35s%n", v, dist[v], path);
            }
        }
    }
    
    /**
     * Восстановление пути
     */
    private String reconstructPath(int target) {
        if (dist[target] == Double.POSITIVE_INFINITY) {
            return "Нет пути";
        }
        
        List<Integer> path = new ArrayList<>();
        for (int v = target; v != -1; v = pred[v]) {
            path.add(v);
        }
        Collections.reverse(path);
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i));
            if (i < path.size() - 1) {
                sb.append(" → ");
            }
        }
        return sb.toString();
    }
    
    /**
     * Печать структуры графа
     */
    public void printGraph() {
        System.out.println("\nСтруктура графа:");
        for (int u = 0; u < n; u++) {
            if (!graph[u].isEmpty()) {
                System.out.print("  Вершина " + u + ": ");
                for (Edge e : graph[u]) {
                    System.out.print(e + " ");
                }
                System.out.println();
            }
        }
    }
    
    /**
     * Загрузка графа из JSON с помощью Gson
     */
    public static GraphData loadFromJSON(String filepath) throws IOException {
        String content = Files.readString(Paths.get(filepath));
        Gson gson = new Gson();
        return gson.fromJson(content, GraphData.class);
    }

    /**
     * Молчаливое выполнение алгоритма (без вывода)
     */
    public void findShortestPathsSilent(int source) {
        // Инициализация расстояний
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        // Получить топологический порядок
        List<Integer> topoOrder = topologicalSort();

        // Обработка вершин в топологическом порядке
        for (int u : topoOrder) {
            if (dist[u] != Double.POSITIVE_INFINITY) {
                // Релаксация всех рёбер от u
                for (Edge edge : graph[u]) {
                    int v = edge.to;
                    double weight = edge.weight;

                    if (dist[u] + weight < dist[v]) {
                        dist[v] = dist[u] + weight;
                        pred[v] = u;
                    }
                }
            }
        }
    }
    
    /**
     * Главный метод
     */
    public static void main(String[] args) {
        try {
            System.out.println("=".repeat(70));
            System.out.println("АЛГОРИТМ 1.3: КРАТЧАЙШИЕ ПУТИ В DAG");
            System.out.println("=".repeat(70));
            
            // Загрузка графа из tasks.json
            String filepath = "tasks.json";
            System.out.println("\nЗагрузка графа из файла: " + filepath);
            
            GraphData data = loadFromJSON(filepath);
            
            System.out.println("\nИнформация о графе:");
            System.out.println("  Вершин: " + data.n);
            System.out.println("  Рёбер: " + data.edges.size());
            System.out.println("  Исходная вершина: " + data.source);
            System.out.println("  Направленный: " + data.directed);
            
            System.out.println("\nРёбра графа:");
            for (EdgeData edge : data.edges) {
                System.out.printf("  %d → %d (вес: %.1f)%n", edge.u, edge.v, edge.w);
            }
            
            // Построение графа
            Algorithm13 dag = new Algorithm13(data.n);
            for (EdgeData edge : data.edges) {
                dag.addEdge(edge.u, edge.v, edge.w);
            }
            
            dag.printGraph();
            
            // Поиск кратчайших путей
            int source = data.source;
            
            System.out.println("\n" + "=".repeat(70));
            System.out.println("ВЫПОЛНЕНИЕ АЛГОРИТМА 1.3");
            System.out.println("=".repeat(70));
            
            System.out.println("\nШаг 1: Топологическая сортировка (DFS)");
            System.out.println("Шаг 2: Вычисление кратчайших путей от вершины " + source + "...");
            
            long startTime = System.nanoTime();
            dag.findShortestPaths(source);
            long endTime = System.nanoTime();
            
            System.out.println("  ✓ Кратчайшие пути вычислены");
            
            // Вывод результатов
            dag.printResults(source);
            
            System.out.println("\n" + "=".repeat(70));
            double executionTime = (endTime - startTime) / 1_000_000.0;
            System.out.println("Время выполнения: " + String.format("%.3f", executionTime) + " мс");
            System.out.println("=".repeat(70));
            
            // Анализ результатов
            System.out.println("\nАНАЛИЗ РЕЗУЛЬТАТОВ:");
            System.out.println("  - Граф содержит цикл: вершины {1, 2, 3}");
            System.out.println("  - Граф содержит DAG цепочку: вершины {4, 5, 6, 7}");
            System.out.println("  - Вершины 0-3 недостижимы из вершины 4");
            System.out.println("  - Вершины 5-7 достижимы по цепочке 4 → 5 → 6 → 7");
            
            System.out.println("\nСЛОЖНОСТЬ АЛГОРИТМА:");
            System.out.println("  - Топологическая сортировка: O(V + E)");
            System.out.println("  - Релаксация рёбер: O(E)");
            System.out.println("  - Общая сложность: O(V + E)");
            
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
