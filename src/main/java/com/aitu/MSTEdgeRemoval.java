package com.aitu;

import com.aitu.Dependencies.*;
import com.aitu.Dependencies.Queue;
import com.aitu.Dependencies.Stack;

import java.util.*;

public class MSTEdgeRemoval {

    private EdgeWeightedGraph graph;
    private Queue<Edge> mstEdges;
    private double mstWeight;
    private Map<Integer, String> nodeNames;

    public MSTEdgeRemoval(EdgeWeightedGraph graph) {
        this.graph = graph;
    }

    public void setNodeNames(Map<Integer, String> nodeNames) {
        this.nodeNames = nodeNames;
    }

    public void buildMSTWithKruskal() {
        Metrics metrics = new Metrics();
        KruskalMST kruskal = new KruskalMST(graph, metrics);

        this.mstEdges = new Queue<>();
        for (Edge e : kruskal.edges()) {
            mstEdges.enqueue(e);
        }
        this.mstWeight = kruskal.weight();
    }

    public void buildMSTWithPrim() {
        Metrics metrics = new Metrics();
        PrimMST prim = new PrimMST(graph, metrics);

        this.mstEdges = new Queue<>();
        for (Edge e : prim.edges()) {
            mstEdges.enqueue(e);
        }
        this.mstWeight = prim.weight();
    }

    public RemovalResult removeAndReplace(Edge edgeToRemove) {
        if (!containsEdge(mstEdges, edgeToRemove)) {
            return new RemovalResult(false, null, null, null,
                    "Edge not found in MST", null, 0);
        }

        StdOut.println("\n[Removing Edge] " + formatEdge(edgeToRemove));

        Queue<Edge> mstWithoutEdge = new Queue<>();
        for (Edge e : mstEdges) {
            if (!edgesEqual(e, edgeToRemove)) {
                mstWithoutEdge.enqueue(e);
            }
        }

        ComponentResult components = findComponents(mstWithoutEdge, edgeToRemove);

        StdOut.print("[Component A] Vertices: ");
        printComponentNames(components.componentA);

        StdOut.print("[Component B] Vertices: ");
        printComponentNames(components.componentB);

        Edge replacement = findReplacementEdge(components.componentA, components.componentB, edgeToRemove);

        if (replacement != null) {
            Queue<Edge> newMST = new Queue<>();
            for (Edge e : mstWithoutEdge) {
                newMST.enqueue(e);
            }
            newMST.enqueue(replacement);

            double newCost = mstWeight - edgeToRemove.weight() + replacement.weight();

            return new RemovalResult(true, replacement,
                    components.componentA, components.componentB,
                    "Replacement edge found", newMST, newCost);
        }

        return new RemovalResult(false, null,
                components.componentA, components.componentB,
                "No replacement edge found", null, 0);
    }

    private ComponentResult findComponents(Queue<Edge> mstWithoutEdge, Edge removedEdge) {
        Bag<Integer>[] adj = (Bag<Integer>[]) new Bag[graph.V()];
        for (int v = 0; v < graph.V(); v++) {
            adj[v] = new Bag<>();
        }

        for (Edge e : mstWithoutEdge) {
            int v = e.either();
            int w = e.other(v);
            adj[v].add(w);
            adj[w].add(v);
        }

        Set<Integer> compA = new HashSet<>();
        int startVertex = removedEdge.either();
        dfs(startVertex, adj, compA);

        Set<Integer> compB = new HashSet<>();
        for (int i = 0; i < graph.V(); i++) {
            if (!compA.contains(i)) {
                compB.add(i);
            }
        }

        return new ComponentResult(compA, compB);
    }

    private void dfs(int start, Bag<Integer>[] adj, Set<Integer> visited) {
        Stack<Integer> stack = new Stack<>();
        stack.push(start);
        visited.add(start);

        while (!stack.isEmpty()) {
            int v = stack.pop();
            for (int neighbor : adj[v]) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    stack.push(neighbor);
                }
            }
        }
    }

    private Edge findReplacementEdge(Set<Integer> compA, Set<Integer> compB, Edge removedEdge) {
        Edge minEdge = null;
        double minWeight = Double.POSITIVE_INFINITY;

        for (Edge edge : graph.edges()) {
            if (edgesEqual(edge, removedEdge)) {
                continue;
            }

            int v = edge.either();
            int w = edge.other(v);

            boolean connectsComponents =
                    (compA.contains(v) && compB.contains(w)) ||
                            (compB.contains(v) && compA.contains(w));

            if (connectsComponents && edge.weight() < minWeight) {
                minWeight = edge.weight();
                minEdge = edge;
            }
        }

        return minEdge;
    }

    private boolean edgesEqual(Edge e1, Edge e2) {
        int v1 = e1.either();
        int w1 = e1.other(v1);
        int v2 = e2.either();
        int w2 = e2.other(v2);

        return (v1 == v2 && w1 == w2) || (v1 == w2 && w1 == v2);
    }

    private boolean containsEdge(Queue<Edge> edges, Edge target) {
        for (Edge e : edges) {
            if (edgesEqual(e, target)) {
                return true;
            }
        }
        return false;
    }

    private String formatEdge(Edge e) {
        int v = e.either();
        int w = e.other(v);
        if (nodeNames != null) {
            return String.format("%s-%s (weight: %.2f)",
                    nodeNames.get(v), nodeNames.get(w), e.weight());
        }
        return String.format("%d-%d (weight: %.2f)", v, w, e.weight());
    }

    private void printComponentNames(Set<Integer> component) {
        List<Integer> sorted = new ArrayList<>(component);
        Collections.sort(sorted);

        if (nodeNames != null) {
            List<String> names = new ArrayList<>();
            for (int i : sorted) {
                names.add(nodeNames.get(i));
            }
            StdOut.println(names);
        } else {
            StdOut.println(sorted);
        }
    }

    private static class ComponentResult {
        Set<Integer> componentA;
        Set<Integer> componentB;

        ComponentResult(Set<Integer> a, Set<Integer> b) {
            this.componentA = a;
            this.componentB = b;
        }
    }

    public static class RemovalResult {
        public final boolean success;
        public final Edge replacementEdge;
        public final Set<Integer> componentA;
        public final Set<Integer> componentB;
        public final String message;
        public final Queue<Edge> newMST;
        public final double newMSTCost;

        RemovalResult(boolean success, Edge replacement, Set<Integer> a, Set<Integer> b,
                      String msg, Queue<Edge> mst, double cost) {
            this.success = success;
            this.replacementEdge = replacement;
            this.componentA = a;
            this.componentB = b;
            this.message = msg;
            this.newMST = mst;
            this.newMSTCost = cost;
        }
    }

    public Queue<Edge> getMSTEdges() { return mstEdges; }
    public double getMSTWeight() { return mstWeight; }
}
