# MST Edge Removal and Replacement

---

## Usage

### Clone

```bash
git clone https://github.com/SoftSarang/DAA_bonus.git
cd DAA_bonus
```

You can run the program directly in your IDE (IntelliJ IDEA, Eclipse, etc.) by executing the BonusTaskRunner class. Alternatively, you can run the program from the command line using Maven:
### Compilation

```bash
mvn compile
```

### Execution

```bash
mvn exec:java
```
---

## Problem Statement

Given a Minimum Spanning Tree (MST) of an edge-weighted undirected graph:
1. Remove a specified edge from the MST
2. Identify the two resulting disconnected components
3. Find a replacement edge to reconnect the components
4. Construct a new MST with minimal weight increase

**Goal:** Implement an efficient algorithm with **O(V + E)** time complexity, significantly faster than rebuilding the MST from scratch.

---

## Algorithm Overview

### Steps

1. **Build MST** using Kruskal's algorithm
2. **Remove Edge** - MST splits into two components
3. **Find Components** using Depth-First Search (DFS)
4. **Find Replacement** - scan for minimum edge connecting components
5. **Construct New MST** by adding replacement edge

---

## Implementation

### Core Classes

**`MSTEdgeRemoval.java`** - Main algorithm implementation
- `buildMSTWithKruskal()` - Builds MST
- `removeAndReplace(Edge e)` - Core algorithm
- `findComponents()` - DFS component detection
- `findReplacementEdge()` - Finds minimum connecting edge

**`BonusTaskRunner.java`** - Demo program
- Loads graphs from JSON
- Runs edge removal algorithm
- Generates output files

**`MSTEdgeRemovalTest.java`** - JUnit test suite with 10 test cases

---

### Input Format

`data/input.json`:
```json
{
  "graphs": [
    {
      "id": 1,
      "nodes": ["V1", "V2", "V3"],
      "edges": [
        {"from": "V1", "to": "V2", "weight": 2.0},
        {"from": "V2", "to": "V3", "weight": 3.0}
      ]
    }
  ]
}
```

### Output

**JSON output** (`bonus_output.json`):
```json
{
  "graphId": 1,
  "originalMSTWeight": 15.6,
  "removedEdge": {"from": "V3", "to": "V5", "weight": 2.1},
  "replacementEdge": {"from": "V5", "to": "V7", "weight": 3.3},
  "componentA": ["V1", "V2", "V3", "V4", "V6", "V7", "V8"],
  "componentB": ["V5"],
  "newMSTWeight": 16.8,
  "weightChange": 1.2
}
```

**Text output** (`bonus_output.txt`) - Human-readable report

---

## Example Run

```
================================================================================
Bonus Task: Edge Removal from an MST
================================================================================

Selected Graph ID: 2

Step 1: Building MST
--------------------------------------------------
MST weight: 15.60
MST edges: 7

Step 2: Original MST
--------------------------------------------------
+-------------+-------------+-------------+
| From        | To          | Weight      |
+-------------+-------------+-------------+
| V1          | V4          |        1.00 |
| V4          | V5          |        2.50 |
| V1          | V2          |        2.00 |
| V2          | V3          |        3.00 |
| V5          | V6          |        1.50 |
| V3          | V6          |        4.00 |
+-------------+-------------+-------------+

Step 3: Edge Removal
--------------------------------------------------
Removing: V4-V5 (2.50)

Step 4: Finding Components
--------------------------------------------------
[Component A] Vertices: [V1, V2, V3, V6]
[Component B] Vertices: [V4, V5]

Step 5: Replacement Edge
--------------------------------------------------
Found: V2-V5 (5.00)

Step 6: Updated MST
--------------------------------------------------
New weight: 18.10
Change: +2.50

Summary:
  Original: 15.60
  New:      18.10
  Change:   +2.50
  Removed:  V4-V5 (2.50)
  Added:    V2-V5 (5.00)
```

---