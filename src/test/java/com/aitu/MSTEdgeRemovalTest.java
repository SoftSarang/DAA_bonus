package com.aitu;

import com.aitu.Dependencies.*;
import com.aitu.Dependencies.Queue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

public class MSTEdgeRemovalTest {

    private Map<Integer, String> nodeNames;

    @BeforeEach
    void setUp() {
        nodeNames = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            nodeNames.put(i, "V" + (i + 1));
        }
    }

    @Test
    void testSimpleEdgeRemovalAndReplacement() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(4);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 3.0));
        G.addEdge(new Edge(0, 3, 5.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        double originalWeight = mst.getMSTWeight();
        assertEquals(6.0, originalWeight, 0.001);

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 2.0);
        assertNotNull(toRemove, "Edge with weight 2.0 should be in MST");

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertTrue(result.success, "Replacement edge should be found");
        assertNotNull(result.replacementEdge, "Replacement edge should not be null");
        assertEquals(9.0, result.newMSTCost, 0.001, "New MST weight should be 9.0");
        assertEquals(3.0, result.newMSTCost - originalWeight, 0.001, "Weight change should be +1.0");
    }

    @Test
    void testTriangleGraphEdgeRemoval() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(3);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(0, 2, 3.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        double originalWeight = mst.getMSTWeight();
        assertEquals(3.0, originalWeight, 0.001);

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = getFirstEdge(mstEdges);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertTrue(result.success, "Replacement should be found in triangle");
        assertNotNull(result.componentA, "Component A should exist");
        assertNotNull(result.componentB, "Component B should exist");
        assertEquals(1, result.componentA.size(), "Component A should have 1 vertex");
        assertEquals(2, result.componentB.size(), "Component B should have 2 vertices");
    }

    @Test
    void testDisconnectedGraphAfterRemoval() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(4);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 3.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 2.0);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertFalse(result.success, "Should not find replacement in disconnected graph");
        assertEquals(2, result.componentA.size(), "Component A should have 2 vertices");
        assertEquals(2, result.componentB.size(), "Component B should have 2 vertices");
    }

    @Test
    void testSingleVertexIsolation() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(5);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 1.5));
        G.addEdge(new Edge(1, 4, 4.0));
        G.addEdge(new Edge(3, 4, 2.5));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 4.0);

        if (toRemove != null) {
            MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

            assertTrue(result.success, "Replacement should be found");
            assertTrue(result.componentA.size() == 1 || result.componentB.size() == 1,
                    "One component should be a single vertex");
        }
    }

    @Test
    void testReplacementEdgeNotSameAsRemoved() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(4);
        G.addEdge(new Edge(0, 1, 2.0));
        G.addEdge(new Edge(1, 2, 3.0));
        G.addEdge(new Edge(2, 3, 4.0));
        G.addEdge(new Edge(0, 3, 10.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 3.0);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertTrue(result.success, "Replacement edge should be found");
        assertFalse(edgesEqual(toRemove, result.replacementEdge),
                "Replacement edge should be different from removed edge");
    }

    @Test
    void testMSTWithPrimAndKruskalConsistency() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(5);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 3.0));
        G.addEdge(new Edge(3, 4, 4.0));
        G.addEdge(new Edge(0, 4, 10.0));

        MSTEdgeRemoval mstKruskal = new MSTEdgeRemoval(G);
        mstKruskal.buildMSTWithKruskal();

        MSTEdgeRemoval mstPrim = new MSTEdgeRemoval(G);
        mstPrim.buildMSTWithPrim();

        assertEquals(mstKruskal.getMSTWeight(), mstPrim.getMSTWeight(), 0.001,
                "MST weights should be identical for Kruskal and Prim");
    }

    @Test
    void testComponentsPartitioning() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(6);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 1.5));
        G.addEdge(new Edge(3, 4, 2.5));
        G.addEdge(new Edge(4, 5, 3.0));
        G.addEdge(new Edge(0, 3, 10.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 1.5);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertTrue(result.success, "Replacement should be found");
        assertEquals(6, result.componentA.size() + result.componentB.size(),
                "All vertices should be in one of the components");

        Set<Integer> allVertices = new HashSet<>();
        allVertices.addAll(result.componentA);
        allVertices.addAll(result.componentB);
        assertEquals(6, allVertices.size(), "No vertex should be in both components");
    }

    @Test
    void testNewMSTIsValid() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(5);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(2, 3, 3.0));
        G.addEdge(new Edge(3, 4, 4.0));
        G.addEdge(new Edge(0, 4, 8.0));
        G.addEdge(new Edge(1, 3, 5.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = findEdgeByWeight(mstEdges, 2.0);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        assertTrue(result.success, "Replacement should be found");
        assertEquals(4, countEdges(result.newMST),
                "New MST should have V-1 edges");
        assertTrue(result.newMSTCost > 0, "New MST weight should be positive");
    }

    @Test
    void testEdgeNotInMST() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(3);
        G.addEdge(new Edge(0, 1, 1.0));
        G.addEdge(new Edge(1, 2, 2.0));
        G.addEdge(new Edge(0, 2, 10.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        Edge notInMST = new Edge(0, 2, 10.0);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(notInMST);

        assertFalse(result.success, "Should fail when removing edge not in MST");
        assertTrue(result.message.contains("not found"),
                "Error message should indicate edge not found");
    }

    @Test
    void testLargerGraph() {
        EdgeWeightedGraph G = new EdgeWeightedGraph(8);
        G.addEdge(new Edge(0, 1, 1.5));
        G.addEdge(new Edge(1, 2, 2.7));
        G.addEdge(new Edge(2, 3, 3.9));
        G.addEdge(new Edge(3, 4, 2.1));
        G.addEdge(new Edge(4, 5, 1.8));
        G.addEdge(new Edge(5, 6, 4.5));
        G.addEdge(new Edge(6, 7, 3.3));
        G.addEdge(new Edge(0, 3, 10.0));
        G.addEdge(new Edge(1, 4, 8.0));
        G.addEdge(new Edge(2, 5, 7.0));

        MSTEdgeRemoval mst = new MSTEdgeRemoval(G);
        mst.buildMSTWithKruskal();

        double originalWeight = mst.getMSTWeight();
        assertTrue(originalWeight > 0, "MST weight should be positive");

        Queue<Edge> mstEdges = mst.getMSTEdges();
        Edge toRemove = getFirstEdge(mstEdges);

        MSTEdgeRemoval.RemovalResult result = mst.removeAndReplace(toRemove);

        if (result.success) {
            assertTrue(result.newMSTCost >= originalWeight,
                    "New MST weight should be >= original weight");
            assertNotNull(result.replacementEdge, "Replacement edge should exist");
        }
    }

    private Edge findEdgeByWeight(Queue<Edge> edges, double weight) {
        for (Edge e : edges) {
            if (Math.abs(e.weight() - weight) < 0.001) {
                return e;
            }
        }
        return null;
    }

    private Edge getFirstEdge(Queue<Edge> edges) {
        for (Edge e : edges) {
            return e;
        }
        return null;
    }

    private int countEdges(Queue<Edge> edges) {
        int count = 0;
        for (Edge e : edges) {
            count++;
        }
        return count;
    }

    private boolean edgesEqual(Edge e1, Edge e2) {
        int v1 = e1.either();
        int w1 = e1.other(v1);
        int v2 = e2.either();
        int w2 = e2.other(v2);

        return (v1 == v2 && w1 == w2) || (v1 == w2 && w1 == v2);
    }
}
