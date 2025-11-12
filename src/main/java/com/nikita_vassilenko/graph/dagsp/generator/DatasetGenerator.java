package com.nikita_vassilenko.graph.dagsp.generator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Dataset Generator for Assignment 4
 * Generates 9 graph datasets with varying sizes, densities, and structures
 */
public class DatasetGenerator {
    
    private Random random;
    
    static class GraphDataset {
        boolean directed = true;
        int n;
        List<Edge> edges;
        int source = 0;
        String weight_model = "edge";
        String description;
        boolean has_cycles;
        String density;
        int num_edges;
        
        static class Edge {
            int u, v;
            double w;
            
            Edge(int u, int v, double w) {
                this.u = u;
                this.v = v;
                this.w = w;
            }
        }
    }
    
    public DatasetGenerator(int seed) {
        this.random = new Random(seed);
    }
    
    /**
     * Generate a DAG (Directed Acyclic Graph)
     */
    public GraphDataset generateDAG(int n, String density, String name) {
        GraphDataset dataset = new GraphDataset();
        dataset.n = n;
        dataset.edges = new ArrayList<>();
        dataset.has_cycles = false;
        dataset.density = density;
        dataset.description = name;
        
        int maxEdges;
        switch (density) {
            case "sparse":
                maxEdges = (int)(n * 1.5);
                break;
            case "medium":
                maxEdges = (int)(n * n * 0.15);
                break;
            case "dense":
                maxEdges = (int)(n * n * 0.3);
                break;
            default:
                maxEdges = n;
        }
        
        Set<String> edgeSet = new HashSet<>();
        int attempts = 0;
        
        while (dataset.edges.size() < maxEdges && attempts < maxEdges * 3) {
            int u = random.nextInt(n - 1);
            int v = u + 1 + random.nextInt(n - u - 1);
            String edgeKey = u + "-" + v;
            
            if (!edgeSet.contains(edgeKey)) {
                double weight = 1 + random.nextInt(10);
                dataset.edges.add(new GraphDataset.Edge(u, v, weight));
                edgeSet.add(edgeKey);
            }
            attempts++;
        }
        
        dataset.num_edges = dataset.edges.size();
        return dataset;
    }
    
    /**
     * Generate a cyclic graph with multiple SCCs
     */
    public GraphDataset generateCyclic(int n, String density, int numSCCs, String name) {
        GraphDataset dataset = new GraphDataset();
        dataset.n = n;
        dataset.edges = new ArrayList<>();
        dataset.has_cycles = true;
        dataset.density = density;
        dataset.description = name + " with " + numSCCs + " SCCs";
        
        // Divide vertices into SCCs
        List<Integer> sccSizes = new ArrayList<>();
        int remaining = n;
        
        for (int i = 0; i < numSCCs - 1; i++) {
            int size = 2 + random.nextInt(Math.max(1, remaining / 2));
            sccSizes.add(size);
            remaining -= size;
        }
        sccSizes.add(remaining);
        
        // Create SCCs
        int currentVertex = 0;
        List<int[]> sccRanges = new ArrayList<>();
        Set<String> edgeSet = new HashSet<>();
        
        for (int sccSize : sccSizes) {
            int start = currentVertex;
            int end = currentVertex + sccSize;
            sccRanges.add(new int[]{start, end});
            
            // Create cycle within SCC
            for (int i = start; i < end; i++) {
                int next = (i == end - 1) ? start : i + 1;
                double weight = 1 + random.nextInt(10);
                dataset.edges.add(new GraphDataset.Edge(i, next, weight));
                edgeSet.add(i + "-" + next);
            }
            
            // Add extra edges within SCC
            int extraEdges = random.nextInt(sccSize / 2 + 1);
            for (int i = 0; i < extraEdges; i++) {
                int u = start + random.nextInt(sccSize);
                int v = start + random.nextInt(sccSize);
                String edgeKey = u + "-" + v;
                
                if (u != v && !edgeSet.contains(edgeKey)) {
                    double weight = 1 + random.nextInt(10);
                    dataset.edges.add(new GraphDataset.Edge(u, v, weight));
                    edgeSet.add(edgeKey);
                }
            }
            
            currentVertex = end;
        }
        
        // Add edges between SCCs (condensation DAG)
        for (int i = 0; i < sccRanges.size() - 1; i++) {
            int[] range1 = sccRanges.get(i);
            int[] range2 = sccRanges.get(i + 1);
            
            int interEdges = 1 + random.nextInt(3);
            for (int j = 0; j < interEdges; j++) {
                int u = range1[0] + random.nextInt(range1[1] - range1[0]);
                int v = range2[0] + random.nextInt(range2[1] - range2[0]);
                String edgeKey = u + "-" + v;
                
                if (!edgeSet.contains(edgeKey)) {
                    double weight = 1 + random.nextInt(10);
                    dataset.edges.add(new GraphDataset.Edge(u, v, weight));
                    edgeSet.add(edgeKey);
                }
            }
        }
        
        dataset.num_edges = dataset.edges.size();
        return dataset;
    }
    
    /**
     * Save dataset to JSON file
     */
    public void saveDataset(GraphDataset dataset, String filename) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(dataset, writer);
        }
    }
    
    /**
     * Main method to generate all 9 datasets
     */
    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("DATASET GENERATOR FOR ASSIGNMENT 4");
        System.out.println("=".repeat(70));
        
        DatasetGenerator generator = new DatasetGenerator(42);
        
        try {
            // Small datasets
            System.out.println("\nGenerating Small datasets...");
            
            generator.random = new Random(1);
            GraphDataset ds1 = generator.generateCyclic(7, "sparse", 2, "Small cyclic sparse");
            generator.saveDataset(ds1, "data/small_cyclic_sparse.json");
            System.out.println("  ✓ small_cyclic_sparse: " + ds1.n + " vertices, " + ds1.num_edges + " edges");
            
            generator.random = new Random(2);
            GraphDataset ds2 = generator.generateCyclic(8, "medium", 3, "Small cyclic medium");
            generator.saveDataset(ds2, "data/small_cyclic_medium.json");
            System.out.println("  ✓ small_cyclic_medium: " + ds2.n + " vertices, " + ds2.num_edges + " edges");
            
            generator.random = new Random(3);
            GraphDataset ds3 = generator.generateDAG(9, "sparse", "Small DAG sparse");
            generator.saveDataset(ds3, "data/small_dag_sparse.json");
            System.out.println("  ✓ small_dag_sparse: " + ds3.n + " vertices, " + ds3.num_edges + " edges");
            
            // Medium datasets
            System.out.println("\nGenerating Medium datasets...");
            
            generator.random = new Random(4);
            GraphDataset ds4 = generator.generateCyclic(12, "sparse", 3, "Medium cyclic sparse");
            generator.saveDataset(ds4, "data/medium_cyclic_sparse.json");
            System.out.println("  ✓ medium_cyclic_sparse: " + ds4.n + " vertices, " + ds4.num_edges + " edges");
            
            generator.random = new Random(5);
            GraphDataset ds5 = generator.generateCyclic(15, "medium", 4, "Medium cyclic medium");
            generator.saveDataset(ds5, "data/medium_cyclic_medium.json");
            System.out.println("  ✓ medium_cyclic_medium: " + ds5.n + " vertices, " + ds5.num_edges + " edges");
            
            generator.random = new Random(6);
            GraphDataset ds6 = generator.generateDAG(18, "medium", "Medium DAG medium");
            generator.saveDataset(ds6, "data/medium_dag_medium.json");
            System.out.println("  ✓ medium_dag_medium: " + ds6.n + " vertices, " + ds6.num_edges + " edges");
            
            // Large datasets
            System.out.println("\nGenerating Large datasets...");
            
            generator.random = new Random(7);
            GraphDataset ds7 = generator.generateCyclic(25, "sparse", 5, "Large cyclic sparse");
            generator.saveDataset(ds7, "data/large_cyclic_sparse.json");
            System.out.println("  ✓ large_cyclic_sparse: " + ds7.n + " vertices, " + ds7.num_edges + " edges");
            
            generator.random = new Random(8);
            GraphDataset ds8 = generator.generateCyclic(35, "medium", 6, "Large cyclic medium");
            generator.saveDataset(ds8, "data/large_cyclic_medium.json");
            System.out.println("  ✓ large_cyclic_medium: " + ds8.n + " vertices, " + ds8.num_edges + " edges");
            
            generator.random = new Random(9);
            GraphDataset ds9 = generator.generateDAG(40, "dense", "Large DAG dense");
            generator.saveDataset(ds9, "data/large_dag_dense.json");
            System.out.println("  ✓ large_dag_dense: " + ds9.n + " vertices, " + ds9.num_edges + " edges");
            
            System.out.println("\n" + "=".repeat(70));
            System.out.println("✓ Successfully generated 9 datasets in /data directory");
            System.out.println("=".repeat(70));
            
        } catch (IOException e) {
            System.err.println("Error generating datasets: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
