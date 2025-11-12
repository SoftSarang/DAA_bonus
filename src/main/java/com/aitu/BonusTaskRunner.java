package com.aitu;

import com.aitu.Dependencies.*;
import com.aitu.Dependencies.Queue;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.util.*;

public class BonusTaskRunner {

    private static Map<Integer, String> nodeNames;
    private static int currentGraphId;

    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("Bonus Task: Edge Removal from an MST");
        System.out.println("=".repeat(80));
        System.out.println();

        try {
            JSONObject data = loadInput();
            JSONArray graphs = data.getJSONArray("graphs");

            int idx = new Random().nextInt(graphs.length());
            JSONObject selectedGraph = graphs.getJSONObject(idx);
            currentGraphId = selectedGraph.getInt("id");

            System.out.println("Selected Graph ID: " + currentGraphId);

            Map<String, Integer> mapping = new HashMap<>();
            nodeNames = new HashMap<>();
            JSONArray vertices = selectedGraph.getJSONArray("nodes");
            for (int i = 0; i < vertices.length(); i++) {
                String name = vertices.getString(i);
                mapping.put(name, i);
                nodeNames.put(i, name);
            }

            EdgeWeightedGraph g = buildGraph(selectedGraph, mapping);

            System.out.println("Loaded graph from input.json");
            System.out.println("Vertices: " + g.V() + ", Edges: " + g.E());
            System.out.println();

            runDemo(g);

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("\n" + "=".repeat(80));
        System.out.println("Done");
        System.out.println("=".repeat(80));
    }

    private static JSONObject loadInput() throws IOException {
        Scanner sc = new Scanner(new File("data/input.json"));
        StringBuilder sb = new StringBuilder();
        while (sc.hasNextLine()) sb.append(sc.nextLine());
        sc.close();
        return new JSONObject(sb.toString());
    }

    private static EdgeWeightedGraph buildGraph(JSONObject graphData, Map<String, Integer> mapping) {
        EdgeWeightedGraph graph = new EdgeWeightedGraph(mapping.size());
        JSONArray edgeList = graphData.getJSONArray("edges");

        for (int i = 0; i < edgeList.length(); i++) {
            JSONObject edgeData = edgeList.getJSONObject(i);
            int from = mapping.get(edgeData.getString("from"));
            int to = mapping.get(edgeData.getString("to"));
            double w = edgeData.getDouble("weight");
            graph.addEdge(new Edge(from, to, w));
        }
        return graph;
    }

    private static void runDemo(EdgeWeightedGraph graph) {
        step(1, "Building MST");

        MSTEdgeRemoval solver = new MSTEdgeRemoval(graph);
        solver.setNodeNames(nodeNames);
        solver.buildMSTWithKruskal();

        double origWeight = solver.getMSTWeight();
        Queue<Edge> origMST = solver.getMSTEdges();

        System.out.println("MST weight: " + String.format("%.2f", origWeight));
        System.out.println("MST edges: " + getEdgeCount(origMST));
        System.out.println();

        step(2, "Original MST");
        showEdges(origMST, origWeight);

        step(3, "Edge Removal");
        Edge removed = pickMiddleEdge(origMST);
        System.out.println("Removing: " + edgeStr(removed));
        System.out.println();

        step(4, "Finding Components");
        MSTEdgeRemoval.RemovalResult res = solver.removeAndReplace(removed);

        System.out.println();

        if (res.success) {
            step(5, "Replacement Edge");
            System.out.println("Found: " + edgeStr(res.replacementEdge));
            System.out.println();

            step(6, "Updated MST");
            System.out.println("New weight: " + String.format("%.2f", res.newMSTCost));
            System.out.println("Change: " + String.format("%+.2f", res.newMSTCost - origWeight));
            System.out.println();

            showEdges(res.newMST, res.newMSTCost);
            summary(origWeight, res.newMSTCost, removed, res.replacementEdge);

            writeFiles(graph, origWeight, origMST, removed, res);
        } else {
            System.out.println("Failed: " + res.message);
            writeFiles(graph, origWeight, origMST, removed, res);
        }
    }

    private static void writeFiles(EdgeWeightedGraph g, double origW, Queue<Edge> origMST,
                                   Edge removed, MSTEdgeRemoval.RemovalResult res) {
        try {
            writeJson(g, origW, origMST, removed, res);
            writeTxt(g, origW, origMST, removed, res);
            System.out.println("\nSaved outputs:");
            System.out.println("  data/output.json");
            System.out.println("  data/output.txt");
        } catch (IOException e) {
            System.err.println("Error writing files: " + e.getMessage());
        }
    }

    private static void writeJson(EdgeWeightedGraph g, double origW, Queue<Edge> origMST,
                                  Edge removed, MSTEdgeRemoval.RemovalResult res) throws IOException {
        JSONObject json = new JSONObject();
        json.put("graphId", currentGraphId);
        json.put("vertices", g.V());
        json.put("edges", g.E());
        json.put("originalMSTWeight", origW);
        json.put("originalMSTEdges", toJsonEdges(origMST));
        json.put("removedEdge", toJsonEdge(removed));

        if (res.success) {
            json.put("success", true);
            json.put("componentA", toJsonComp(res.componentA));
            json.put("componentB", toJsonComp(res.componentB));
            json.put("replacementEdge", toJsonEdge(res.replacementEdge));
            json.put("newMSTWeight", res.newMSTCost);
            json.put("weightChange", res.newMSTCost - origW);
            json.put("newMSTEdges", toJsonEdges(res.newMST));
        } else {
            json.put("success", false);
            json.put("message", res.message);
            json.put("componentA", toJsonComp(res.componentA));
            json.put("componentB", toJsonComp(res.componentB));
        }

        FileWriter fw = new FileWriter("data/output.json");
        fw.write(json.toString(2));
        fw.close();
    }

    private static void writeTxt(EdgeWeightedGraph g, double origW, Queue<Edge> origMST,
                                 Edge removed, MSTEdgeRemoval.RemovalResult res) throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter("data/output.txt"));

        pw.println("=".repeat(80));
        pw.println("MST Edge Removal - Results");
        pw.println("=".repeat(80));
        pw.println();

        pw.println("Graph Info:");
        pw.println("  ID: " + currentGraphId);
        pw.println("  Vertices: " + g.V());
        pw.println("  Edges: " + g.E());
        pw.println();

        pw.println("Original MST:");
        pw.println("  Weight: " + String.format("%.2f", origW));
        pw.println("  Edges: " + getEdgeCount(origMST));
        for (Edge e : origMST) {
            pw.println("    " + edgeStr(e));
        }
        pw.println();

        pw.println("Removed: " + edgeStr(removed));
        pw.println();

        pw.println("Components:");
        pw.println("  A: " + compStr(res.componentA));
        pw.println("  B: " + compStr(res.componentB));
        pw.println();

        if (res.success) {
            pw.println("Replacement: " + edgeStr(res.replacementEdge));
            pw.println();
            pw.println("New MST:");
            pw.println("  Weight: " + String.format("%.2f", res.newMSTCost));
            pw.println("  Change: " + String.format("%+.2f", res.newMSTCost - origW));
            for (Edge e : res.newMST) {
                pw.println("    " + edgeStr(e));
            }
        } else {
            pw.println("Status: " + res.message);
        }

        pw.println();
        pw.println("=".repeat(80));
        pw.close();
    }

    private static JSONObject toJsonEdge(Edge e) {
        JSONObject j = new JSONObject();
        int v = e.either(), w = e.other(v);
        j.put("from", nodeNames.get(v));
        j.put("to", nodeNames.get(w));
        j.put("weight", e.weight());
        return j;
    }

    private static JSONArray toJsonEdges(Queue<Edge> edges) {
        JSONArray arr = new JSONArray();
        for (Edge e : edges) arr.put(toJsonEdge(e));
        return arr;
    }

    private static JSONArray toJsonComp(Set<Integer> comp) {
        JSONArray arr = new JSONArray();
        List<Integer> sorted = new ArrayList<>(comp);
        Collections.sort(sorted);
        for (int i : sorted) arr.put(nodeNames.get(i));
        return arr;
    }

    private static String compStr(Set<Integer> comp) {
        List<String> names = new ArrayList<>();
        List<Integer> sorted = new ArrayList<>(comp);
        Collections.sort(sorted);
        for (int i : sorted) names.add(nodeNames.get(i));
        return names.toString();
    }

    private static Edge pickMiddleEdge(Queue<Edge> edges) {
        int target = getEdgeCount(edges) / 2;
        int cnt = 0;
        for (Edge e : edges) {
            if (cnt++ == target) return e;
        }
        for (Edge e : edges) return e;
        return null;
    }

    private static int getEdgeCount(Queue<Edge> edges) {
        int cnt = 0;
        for (Edge e : edges) cnt++;
        return cnt;
    }

    private static void showEdges(Queue<Edge> edges, double total) {
        System.out.println("+-------------+-------------+-------------+");
        System.out.println("| From        | To          | Weight      |");
        System.out.println("+-------------+-------------+-------------+");

        for (Edge e : edges) {
            int v = e.either(), w = e.other(v);
            System.out.printf("| %-11s | %-11s | %11.2f |%n",
                    nodeNames.get(v), nodeNames.get(w), e.weight());
        }

        System.out.println("+-------------+-------------+-------------+");
        System.out.printf("| Total                     | %11.2f |%n", total);
        System.out.println("+-----------------------------+-----------+");
        System.out.println();
    }

    private static void summary(double old, double newW, Edge rem, Edge add) {
        int vr = rem.either(), wr = rem.other(vr);
        int va = add.either(), wa = add.other(va);

        System.out.println("\nSummary:");
        System.out.println("  Original: " + String.format("%.2f", old));
        System.out.println("  New:      " + String.format("%.2f", newW));
        System.out.println("  Change:   " + String.format("%+.2f", newW - old));
        System.out.println("  Removed:  " + nodeNames.get(vr) + "-" + nodeNames.get(wr) +
                " (" + String.format("%.2f", rem.weight()) + ")");
        System.out.println("  Added:    " + nodeNames.get(va) + "-" + nodeNames.get(wa) +
                " (" + String.format("%.2f", add.weight()) + ")");
    }

    private static String edgeStr(Edge e) {
        int v = e.either(), w = e.other(v);
        return nodeNames.get(v) + "-" + nodeNames.get(w) +
                " (" + String.format("%.2f", e.weight()) + ")";
    }

    private static void step(int n, String title) {
        System.out.println("Step " + n + ": " + title);
        System.out.println("-".repeat(50));
    }
}
