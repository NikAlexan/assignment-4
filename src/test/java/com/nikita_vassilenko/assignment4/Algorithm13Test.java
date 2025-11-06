package com.nikita_vassilenko.assignment4;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Algorithm 1.3 - DAG Shortest Paths
 */
public class Algorithm13Test {
    
    private Algorithm13 dag;
    
    @BeforeEach
    public void setUp() {
        dag = new Algorithm13(5);
    }
    
    @Test
    @DisplayName("Test simple linear DAG: 0→1→2→3→4")
    public void testLinearDAG() {
        // Create chain: 0→1→2→3→4
        dag.addEdge(0, 1, 1);
        dag.addEdge(1, 2, 2);
        dag.addEdge(2, 3, 3);
        dag.addEdge(3, 4, 4);
        
        dag.findShortestPaths(0);
        
        // Проверка расстояний
        assertEquals(0.0, dag.dist[0], "Distance to source should be 0");
        assertEquals(1.0, dag.dist[1], "Distance to vertex 1 should be 1");
        assertEquals(3.0, dag.dist[2], "Distance to vertex 2 should be 3");
        assertEquals(6.0, dag.dist[3], "Distance to vertex 3 should be 6");
        assertEquals(10.0, dag.dist[4], "Distance to vertex 4 should be 10");
    }
    
    @Test
    @DisplayName("Test DAG with multiple paths")
    public void testDAGMultiplePaths() {
        // Graph:
        //   0 → 1 (weight 1)
        //   0 → 2 (weight 4)
        //   1 → 2 (weight 2)
        //   1 → 3 (weight 5)
        //   2 → 3 (weight 1)
        
        Algorithm13 g = new Algorithm13(4);
        g.addEdge(0, 1, 1);
        g.addEdge(0, 2, 4);
        g.addEdge(1, 2, 2);
        g.addEdge(1, 3, 5);
        g.addEdge(2, 3, 1);
        
        g.findShortestPaths(0);
        
        // Shortest path to 2: 0→1→2 = 1+2 = 3 (not 4)
        assertEquals(3.0, g.dist[2], "Shortest path to 2 should be 3");
        
        // Shortest path to 3: 0→1→2→3 = 1+2+1 = 4
        assertEquals(4.0, g.dist[3], "Shortest path to 3 should be 4");
    }
    
    @Test
    @DisplayName("Test unreachable vertices")
    public void testUnreachableVertices() {
        // Create disconnected graph
        dag.addEdge(0, 1, 1);
        dag.addEdge(1, 2, 1);
        dag.addEdge(3, 4, 1);  // 3→4 not connected to 0→1→2
        
        dag.findShortestPaths(0);
        
        assertEquals(0.0, dag.dist[0]);
        assertEquals(1.0, dag.dist[1]);
        assertEquals(2.0, dag.dist[2]);
        assertEquals(Double.POSITIVE_INFINITY, dag.dist[3], "Vertex 3 should be unreachable");
        assertEquals(Double.POSITIVE_INFINITY, dag.dist[4], "Vertex 4 should be unreachable");
    }
    
    @Test
    @DisplayName("Test single vertex")
    public void testSingleVertex() {
        Algorithm13 g = new Algorithm13(1);
        g.findShortestPaths(0);
        
        assertEquals(0.0, g.dist[0], "Distance to single vertex should be 0");
    }
    
    @Test
    @DisplayName("Test topological sort")
    public void testTopologicalSort() {
        // Create DAG: 0→1→2, 0→3
        dag.addEdge(0, 1, 1);
        dag.addEdge(1, 2, 1);
        dag.addEdge(0, 3, 1);
        
        var topoOrder = dag.topologicalSort();
        
        // Verify size
        assertEquals(5, topoOrder.size(), "Should have all 5 vertices");
        
        // Verify topological property: vertex 0 before 1, 1 before 2, 0 before 3
        int pos0 = topoOrder.indexOf(0);
        int pos1 = topoOrder.indexOf(1);
        int pos2 = topoOrder.indexOf(2);
        int pos3 = topoOrder.indexOf(3);
        
        assertTrue(pos0 < pos1, "0 should come before 1");
        assertTrue(pos1 < pos2, "1 should come before 2");
        assertTrue(pos0 < pos3, "0 should come before 3");
    }
}
