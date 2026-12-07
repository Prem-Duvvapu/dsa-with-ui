package com.dsa.ui.service;

import com.dsa.ui.catalog.ProblemProvider;
import com.dsa.ui.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DpService implements ProblemProvider {

    private final Map<String, ProblemDetail> problems = new LinkedHashMap<>();

    public DpService() {
        initProblems();
    }

    public List<ProblemDetail> getAllProblems() {
        return new ArrayList<>(problems.values());
    }

    public ProblemDetail getProblemById(String id) {
        return problems.get(id);
    }

    private void initProblems() {
        // 1. Climbing Stairs
        problems.put("climbing-stairs", new ProblemDetail(
            "climbing-stairs", "Climbing Stairs (1D DP)", "DP - Basic DP", "Dynamic Programming", "Easy",
            "Find total distinct ways to climb N stairs taking 1 or 2 steps.",
            """
            // Java Climbing Stairs (LeetCode 70) - tabulated
            public int climbStairs(int n) {
                int[] ways = new int[n + 1];
                ways[0] = 1; ways[1] = 1;
                for (int i = 2; i <= n; i++) {
                    ways[i] = ways[i - 1] + ways[i - 2];
                }
                return ways[n];
            }
            """,
            null, null, null, createArrayState(new int[]{1, 1, 2, 3, 5, 8}, -1, -1), null, null, null,
            new ComplexityDetail(
                "O(N)",
                "Fills one cell per stair, each from two already-known cells.",
                "1D tabulation",
                "O(N)",
                "Keeps the whole ways table so every dependency stays visible.",
                "DP table",
                "Auxiliary Space: O(N)",
                "DP table"), "DpTable"
        ));

        // 2. Frog Jump
        problems.put("frog-jump", new ProblemDetail(
            "frog-jump", "Frog Jump (Min Energy 1D DP)", "DP - Basic DP", "Dynamic Programming", "Easy",
            "Find min energy for frog to reach stair N-1 jumping 1 or 2 stairs.",
            """
            // Java Frog Jump (Striver A2Z Sheet) - tabulated
            public int frogJump(int n, int[] heights) {
                int[] energy = new int[n];
                energy[0] = 0;
                for (int i = 1; i < n; i++) {
                    int jumpOne = energy[i - 1] + Math.abs(heights[i] - heights[i - 1]);
                    int jumpTwo = (i > 1)
                            ? energy[i - 2] + Math.abs(heights[i] - heights[i - 2])
                            : Integer.MAX_VALUE;
                    energy[i] = Math.min(jumpOne, jumpTwo);
                }
                return energy[n - 1];
            }
            """,
            null, null, null, createArrayState(new int[]{10, 50, 40, 30}, -1, -1), null, null, null,
            new ComplexityDetail(
                "O(N)",
                "Decides each stair once by comparing its two reachable predecessors.",
                "1D tabulation",
                "O(N)",
                "Keeps the whole energy table so both candidate transitions stay visible.",
                "DP table",
                "Auxiliary Space: O(N)",
                "DP table"), "DpTable"
        ));

        // 3. 0/1 Knapsack
        problems.put("knapsack-01", new ProblemDetail(
            "knapsack-01", "0/1 Knapsack Problem", "DP - Subsequences", "Dynamic Programming", "Medium",
            "Maximize total value of items in knapsack of capacity W.",
            """
            // Java 0/1 Knapsack DP
            public int knapsack(int[] wt, int[] val, int n, int W) {
                int[] dp = new int[W + 1];
                for (int i = 0; i < n; i++) {
                    for (int w = W; w >= wt[i]; w--) {
                        dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
                    }
                }
                return dp[W];
            }
            """,
            null, null, null, createArrayState(new int[]{0, 0, 10, 10, 15, 25}, -1, -1), null, null, null,
            new ComplexityDetail("O(N * W)", "Time Complexity: N items x Capacity W table.", "2D/1D DP", "O(W)", "Space Complexity: 1D array space-optimized DP table.", "DP Array", "Auxiliary Space: O(W)", "Memory"), "DpTable"
        ));

        // 4. Longest Common Subsequence
        problems.put("longest-common-subsequence", new ProblemDetail(
            "longest-common-subsequence", "Longest Common Subsequence", "DP - Strings", "Dynamic Programming", "Medium",
            "Find length of longest common subsequence between text1 and text2.",
            """
            // Java LCS DP (LeetCode 1143)
            public int longestCommonSubsequence(String text1, String text2) {
                int m = text1.length(), n = text2.length();
                int[][] dp = new int[m + 1][n + 1];
                for (int i = 1; i <= m; i++) {
                    for (int j = 1; j <= n; j++) {
                        if (text1.charAt(i - 1) == text2.charAt(j - 1)) dp[i][j] = 1 + dp[i - 1][j - 1];
                        else dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                    }
                }
                return dp[m][n];
            }
            """,
            null, null, null, null, null, null, createDefaultDpGrid(),
            new ComplexityDetail("O(M * N)", "Time Complexity: Table size M x N.", "2D String DP", "O(M * N)", "Space Complexity: 2D DP matrix table.", "Matrix", "Auxiliary Space: O(M * N)", "Memory"), "DpTable"
        ));

        // Bulk register remaining 50 DP problems
        populateRemainingDpProblems();
    }

    private void populateRemainingDpProblems() {
        String[][] list = new String[][]{
            {"frog-jump-k-distance", "Frog Jump with K Distances", "DP - Basic DP", "Medium", "Min energy for frog to jump at most K steps."},
            {"max-sum-non-adjacent", "Max Sum of Non-Adjacent Elements", "DP - Basic DP", "Medium", "Maximize sum of subsequence with no two adjacent elements picked."},
            {"house-robber-2", "House Robber II", "DP - Basic DP", "Medium", "Rob houses arranged in a circle (first & last adjacent)."},
            {"ninjas-training", "Ninja's Training", "DP - Grids", "Medium", "Maximize Ninja's merit points over N days with 3 activities."},
            {"grid-unique-paths", "Grid Unique Paths", "DP - Grids", "Medium", "Count unique paths from top-left (0,0) to bottom-right (m-1,n-1)."},
            {"unique-paths-2", "Unique Paths II", "DP - Grids", "Medium", "Grid unique paths with obstacles grid[i][j] == 1."},
            {"minimum-falling-path-sum", "Minimum Falling Path Sum", "DP - Grids", "Medium", "Find min falling path sum from top row to bottom row."},
            {"triangle-min-path-sum", "Triangle Minimum Path Sum", "DP - Grids", "Medium", "Find min path sum from top to bottom of triangle grid."},
            {"ninja-and-his-friends", "Ninja and His Friends (3D DP)", "DP - Grids", "Hard", "Maximize chocolates collected by 2 friends starting at (0,0) and (0,c-1)."},
            {"subset-sum-equal-target", "Subset Sum Equal to Target", "DP - Subsequences", "Medium", "Check if there exists a subset with sum equal to target K."},
            {"partition-equal-subset-sum", "Partition Equal Subset Sum", "DP - Subsequences", "Medium", "Partition array into 2 subsets of equal sum totalSum / 2."},
            {"partition-set-min-abs-diff", "Partition Set Min Absolute Sum Difference", "DP - Subsequences", "Hard", "Partition set into 2 subsets minimizing |sum1 - sum2|."},
            {"count-subsets-with-sum-k", "Count Subsets with Sum K", "DP - Subsequences", "Medium", "Count total subsets whose sum equals target K."},
            {"count-partitions-given-diff", "Count Partitions with Given Difference", "DP - Subsequences", "Medium", "Count partitions s1 - s2 = D using subset sum K = (total + D)/2."},
            {"assign-cookies-dp", "Assign Cookies DP", "DP - Subsequences", "Easy", "Maximize cookie assignment satisfaction using DP."},
            {"minimum-coins-dp", "Minimum Coins (Coin Change 1)", "DP - Subsequences", "Medium", "Min coins needed to make target amount X."},
            {"target-sum-dp", "Target Sum", "DP - Subsequences", "Medium", "Assign '+' and '-' signs to elements to reach target sum."},
            {"coin-change-2", "Coin Change 2 (Ways to Make Amount)", "DP - Subsequences", "Medium", "Count total combinations to make target sum using unlimited coins."},
            {"unbounded-knapsack", "Unbounded Knapsack", "DP - Subsequences", "Medium", "Maximize value in knapsack with infinite item reuse."},
            {"rod-cutting-problem", "Rod Cutting Problem", "DP - Subsequences", "Medium", "Maximize value by cutting rod of length N into pieces."},
            {"print-longest-common-subsequence", "Print Longest Common Subsequence", "DP - Strings", "Medium", "Reconstruct and print the actual LCS string using DP table backtrack."},
            {"longest-common-substring", "Longest Common Substring", "DP - Strings", "Medium", "Find length of longest contiguous common substring."},
            {"longest-palindromic-subsequence", "Longest Palindromic Subsequence", "DP - Strings", "Medium", "LCS of string s and its reverse reverse(s)."},
            {"min-insertions-palindrome", "Min Insertions to Make String Palindrome", "DP - Strings", "Medium", "Min insertions = length(s) - Longest Palindromic Subsequence."},
            {"min-insertions-deletions-a-b", "Min Insertions/Deletions Convert A to B", "DP - Strings", "Medium", "Convert A to B = (lenA - LCS) deletions + (lenB - LCS) insertions."},
            {"shortest-common-supersequence", "Shortest Common Supersequence", "DP - Strings", "Hard", "Find shortest supersequence string containing both A and B as subsequences."},
            {"distinct-subsequences", "Distinct Subsequences", "DP - Strings", "Hard", "Count distinct occurrences of string T as a subsequence of string S."},
            {"edit-distance", "Edit Distance", "DP - Strings", "Hard", "Min operations (insert, delete, replace) to convert word1 to word2."},
            {"wildcard-matching", "Wildcard Matching", "DP - Strings", "Hard", "Match string with pattern containing '?' and '*' wildcard characters."},
            {"best-time-stock-1", "Best Time to Buy & Sell Stock I", "DP - Stocks", "Easy", "Max profit buying once and selling once."},
            {"best-time-stock-2", "Best Time to Buy & Sell Stock II", "DP - Stocks", "Medium", "Max profit with unlimited buy & sell transactions."},
            {"best-time-stock-3", "Best Time to Buy & Sell Stock III", "DP - Stocks", "Hard", "Max profit with at most 2 buy & sell transactions."},
            {"best-time-stock-4", "Best Time to Buy & Sell Stock IV", "DP - Stocks", "Hard", "Max profit with at most K buy & sell transactions."},
            {"stock-cooldown", "Buy & Sell Stock with Cooldown", "DP - Stocks", "Medium", "Max profit with 1 day cooldown after selling."},
            {"stock-transaction-fee", "Buy & Sell Stock with Transaction Fee", "DP - Stocks", "Medium", "Max profit with transaction fee per completed trade."},
            {"longest-increasing-subsequence", "Longest Increasing Subsequence", "DP - LIS", "Medium", "Find the LIS length with bottom-up DP over the current and previously chosen indices."},
            {"print-lis", "Print Longest Increasing Subsequence", "DP - LIS", "Medium", "Reconstruct and print the actual LIS sequence using hash parent array."},
            {"lis-binary-search", "LIS Using Binary Search", "DP - LIS", "Medium", "Find LIS length in O(N log N) time using Patience Sorting / lower_bound."},
            {"longest-string-chain", "Longest String Chain", "DP - LIS", "Medium", "Find longest chain of words where wordA is predecessor of wordB."},
            {"longest-bitonic-subsequence", "Longest Bitonic Subsequence", "DP - LIS", "Medium", "Longest subsequence increasing then decreasing LIS + LDS."},
            {"number-of-lis", "Number of Longest Increasing Subsequences", "DP - LIS", "Medium", "Count total number of subsequences attaining maximum LIS length."},
            {"largest-divisible-subset", "Largest Divisible Subset", "DP - LIS", "Medium", "Find largest subset where every pair satisfies arr[i] % arr[j] == 0."},
            {"matrix-chain-multiplication", "Matrix Chain Multiplication", "DP - MCM", "Hard", "Find min scalar multiplications to multiply N matrices."},
            {"mcm-cost-eval", "Mining Diamonds / MCM Cost Eval", "DP - MCM", "Hard", "Partition DP optimal matrix parenthesization cost."},
            {"burst-balloons", "Burst Balloons", "DP - MCM", "Hard", "Maximize coins from bursting balloons using interval DP."},
            {"evaluate-boolean-expression", "Evaluate Expression to True", "DP - MCM", "Hard", "Count ways to parenthesize boolean expression to evaluate to True."},
            {"palindrome-partitioning-2", "Palindrome Partitioning II", "DP - MCM", "Hard", "Find minimum cuts needed to partition string into palindromes."},
            {"partition-array-max-sum", "Partition Array for Maximum Sum", "DP - MCM", "Medium", "Partition array into subarrays of max length K maximizing total sum."},
            {"matrix-chain-multiplication-theory", "MCM Theory & Partition Pattern", "DP - MCM", "Easy", "Partition DP interval pattern theory f(i, j)."},
            {"max-rectangle-area-all-ones", "Max Rectangle Area with All 1s", "DP - Squares", "Hard", "Find max area 1s rectangle in 2D grid using Histogram DP."},
            {"count-square-submatrices", "Count Square Submatrices with All Ones", "DP - Squares", "Medium", "Count total square submatrices having all 1s in 2D binary grid."}
        };

        for (String[] p : list) {
            String id = p[0]; String title = p[1]; String cat = p[2]; String diff = p[3]; String desc = p[4];
            problems.put(id, new ProblemDetail(
                id, title, cat, "Dynamic Programming", diff, desc,
                String.format("// Java Implementation for %s\npublic int solve() {\n    // DP Striver A2Z Implementation\n    return 0;\n}", title),
                null, null, null, createArrayState(new int[]{1, 2, 3, 4}, -1, -1), null, null, null,
                bulkComplexity(id), bulkDsType(id).wireValue()
            ));
        }
    }

    private static DsType bulkDsType(String id) {
        return switch (id) {
            case "frog-jump-k-distance", "max-sum-non-adjacent", "house-robber-2",
                    "grid-unique-paths", "unique-paths-2",
                    "minimum-falling-path-sum", "triangle-min-path-sum", "ninjas-training",
                    "longest-increasing-subsequence", "lis-binary-search", "print-lis",
                    "subset-sum-equal-target", "partition-equal-subset-sum",
                    "count-subsets-with-sum-k", "count-partitions-given-diff",
                    "minimum-coins-dp", "coin-change-2",
                    "matrix-chain-multiplication", "burst-balloons", "unbounded-knapsack",
                    "edit-distance", "wildcard-matching", "ninja-and-his-friends" ->
                    DsType.DP_TABLE;
            case "count-square-submatrices" -> DsType.MATRIX;
            // The histogram, not the board — see MaxRectangleAreaTracer.dsType().
            case "max-rectangle-area-all-ones" -> DsType.ARRAY;
            default -> DsType.DP_TABLE;
        };
    }

    private static ComplexityDetail bulkComplexity(String id) {
        return switch (id) {
            case "distinct-subsequences" -> new ComplexityDetail(
                    "O(M * N)",
                    "M and N are source and target lengths. Within the nonempty visualizer domain, "
                            + "fills every prefix pair once with constant work per cell; the exact base-inclusive bound is O((M+1)*(N+1)).",
                    "Prefix position-selection tabulation",
                    "O(M * N)",
                    "Retains the full (M+1) by (N+1) long-count table. The scalar output uses O(1); "
                            + "animation snapshots and visualization bookkeeping are excluded.",
                    "Full prefix-count table",
                    "Auxiliary Space: O(M * N)",
                    "Full DP table; scalar output");
            case "edit-distance" -> new ComplexityDetail(
                    "O(M * N)",
                    "M and N are the source and target lengths. Within the nonempty visualizer domain, "
                            + "fills every prefix pair once with constant work per cell; the exact base-inclusive bound is O((M+1)*(N+1)).",
                    "Prefix edit-distance tabulation",
                    "O(M * N)",
                    "Retains the full (M+1) by (N+1) prefix table. The scalar output uses O(1); "
                            + "animation snapshots and visualization bookkeeping are excluded.",
                    "Full prefix table",
                    "Auxiliary Space: O(M * N)",
                    "Full DP table; scalar output");
            case "longest-palindromic-subsequence" -> new ComplexityDetail(
                    "O(N^2)",
                    "Compares all N by N prefix pairs of the text and its reversal, with constant work per cell.",
                    "Prefix LCS against reversal",
                    "O(N^2)",
                    "Retains the full (N+1) by (N+1) table. Reversing the text uses O(N) additional storage; "
                            + "the scalar output uses O(1). Animation snapshots are excluded.",
                    "Full prefix table and reversal",
                    "Auxiliary Space: O(N^2)",
                    "Full DP table; scalar output");
            case "count-square-submatrices" -> new ComplexityDetail(
                    "O(R * C)",
                    "Visits each of R rows and C columns once, inspecting at most three neighbours per cell.",
                    "In-place square-ending tabulation",
                    "O(1)",
                    "Rewrites the matrix in place with constant auxiliary space. Input conversion uses O(R * C) "
                            + "storage; the scalar output uses O(1). Animation snapshots are excluded.",
                    "In-place matrix update",
                    "Auxiliary Space: O(1)",
                    "Input matrix reused; scalar output");
            case "longest-increasing-subsequence" -> new ComplexityDetail(
                    "O(N^2)",
                    "Fills one reachable state for each (index, previous-index) pair.",
                    "Two-dimensional LIS recurrence",
                    "O(N^2)",
                    "Stores (N+1) x (N+1) value and computed-state tables.",
                    "DP table",
                    "Auxiliary Space: O(N^2)",
                    "DP table");
            case "lis-binary-search" -> new ComplexityDetail(
                    "O(N log N)",
                    "Binary-searches the sorted tails prefix once for each input value.",
                    "Patience sorting / lower_bound",
                    "O(N)",
                    "Stores at most N candidate tails.",
                    "Tails array",
                    "Auxiliary Space: O(N)",
                    "Tails array");
            case "max-sum-non-adjacent" -> new ComplexityDetail(
                    "O(N)",
                    "Decides each index once between taking it and skipping it.",
                    "1D tabulation",
                    "O(N)",
                    "Keeps one best-sum cell per index.",
                    "DP table",
                    "Auxiliary Space: O(N)",
                    "DP table");
            case "house-robber-2" -> new ComplexityDetail(
                    "O(N)",
                    "Runs the linear non-adjacent recurrence twice, each over N-1 houses.",
                    "Circle broken into two linear passes",
                    "O(N)",
                    "Keeps one row per pass.",
                    "DP table",
                    "Auxiliary Space: O(N)",
                    "DP table");
            case "grid-unique-paths" -> new ComplexityDetail(
                    "O(M * N)",
                    "Fills one cell per grid position, each from two neighbours.",
                    "2D tabulation",
                    "O(M * N)",
                    "Keeps the whole M by N table so both directions of dependency stay "
                            + "visible.",
                    "DP table",
                    "Auxiliary Space: O(M * N)",
                    "DP table");
            case "unique-paths-2" -> new ComplexityDetail(
                    "O(M * N)",
                    "Fills one cell per grid position; an obstacle short-circuits to 0.",
                    "2D tabulation with missing neighbours defaulting to 0",
                    "O(M * N)",
                    "Keeps the whole M by N table plus which cells are excluded.",
                    "DP table",
                    "Auxiliary Space: O(M * N)",
                    "DP table");
            case "ninjas-training" -> new ComplexityDetail(
                    "O(N)",
                    "Fills three cells per day, each comparing exactly two predecessors.",
                    "2D tabulation, three columns wide",
                    "O(N)",
                    "Keeps the whole N by 3 table so the excluded predecessor stays visible.",
                    "DP table",
                    "Auxiliary Space: O(N)",
                    "DP table");
            case "minimum-falling-path-sum" -> new ComplexityDetail(
                    "O(N^2)",
                    "Fills one cell per matrix position, each from up to three "
                            + "predecessors, then reduces across the last row.",
                    "2D tabulation with a final row-wide minimum",
                    "O(N^2)",
                    "Keeps the whole N by N table so every candidate predecessor stays "
                            + "visible.",
                    "DP table",
                    "Auxiliary Space: O(N^2)",
                    "DP table");
            case "triangle-min-path-sum" -> new ComplexityDetail(
                    "O(N^2)",
                    "Fills one cell per triangle position, each from two children below it.",
                    "2D tabulation, bottom-up",
                    "O(N^2)",
                    "Keeps the whole N by N table plus which cells fall outside the "
                            + "triangle's shape.",
                    "DP table",
                    "Auxiliary Space: O(N^2)",
                    "DP table");
            case "frog-jump-k-distance" -> new ComplexityDetail(
                    "O(N * K)",
                    "Weighs up to K reachable predecessors for each of the N stairs.",
                    "1D tabulation over a K-wide window",
                    "O(N)",
                    "Keeps one energy cell per stair.",
                    "DP table",
                    "Auxiliary Space: O(N)",
                    "DP table");
            case "print-lis" -> new ComplexityDetail(
                    "O(N^2)",
                    "Compares each index with every earlier index before following parent links.",
                    "Quadratic predecessor DP",
                    "O(N)",
                    "Stores N DP lengths, N parent links, and the reconstructed sequence.",
                    "DP and parent arrays",
                    "Auxiliary Space: O(N)",
                    "DP and parent arrays");
            case "subset-sum-equal-target" -> new ComplexityDetail(
                    "O(N * Target)",
                    "Fills one cell per (items considered, sum) pair, each from two "
                            + "predecessors.",
                    "2D boolean reachability tabulation",
                    "O(N * Target)",
                    "Keeps the whole N by Target table so both the skip and take "
                            + "predecessors stay visible.",
                    "DP table",
                    "Auxiliary Space: O(N * Target)",
                    "DP table");
            case "partition-equal-subset-sum" -> new ComplexityDetail(
                    "O(N * Target)",
                    "An odd total sum short-circuits in O(N); otherwise reduces to "
                            + "subset-sum with Target = totalSum / 2.",
                    "Odd-sum short-circuit, else 2D boolean reachability tabulation",
                    "O(N * Target)",
                    "Keeps the whole N by Target table so both the skip and take "
                            + "predecessors stay visible.",
                    "DP table",
                    "Auxiliary Space: O(N * Target)",
                    "DP table");
            case "count-subsets-with-sum-k" -> new ComplexityDetail(
                    "O(N * Target)",
                    "Fills one cell per (item count, sum) pair, each from two predecessors.",
                    "2D counting tabulation",
                    "O(N * Target)",
                    "Keeps the whole (N+1) by (Target+1) count table so both the skip and "
                            + "take contributions stay visible.",
                    "DP table",
                    "Auxiliary Space: O(N * Target)",
                    "DP table");
            case "count-partitions-given-diff" -> new ComplexityDetail(
                    "O(N * Target)",
                    "Reduces algebraically to counting subsets summing to "
                            + "(totalSum + D) / 2, then fills that same (N+1) by "
                            + "(Target+1) count table.",
                    "2D counting tabulation via algebraic reduction",
                    "O(N * Target)",
                    "Keeps the whole (N+1) by (Target+1) count table so both the skip and "
                            + "take contributions stay visible.",
                    "DP table",
                    "Auxiliary Space: O(N * Target)",
                    "DP table");
            case "minimum-coins-dp" -> new ComplexityDetail(
                    "O(N * Amount)",
                    "Fills one cell per (denomination count, amount) pair; reusing a coin "
                            + "reads back along the same row instead of climbing to a new one.",
                    "Unbounded-knapsack tabulation",
                    "O(N * Amount)",
                    "Keeps the whole (N+1) by (Amount+1) table so both the reuse read and "
                            + "the skip read stay visible.",
                    "DP table",
                    "Auxiliary Space: O(N * Amount)",
                    "DP table");
            case "coin-change-2" -> new ComplexityDetail(
                    "O(N * Amount)",
                    "Fills one cell per (denomination count, amount) pair; counts add rather "
                            + "than compare, but the same same-row reuse read applies.",
                    "Unbounded-knapsack tabulation",
                    "O(N * Amount)",
                    "Keeps the whole (N+1) by (Amount+1) table of combination counts.",
                    "DP table",
                    "Auxiliary Space: O(N * Amount)",
                    "DP table");
            default -> new ComplexityDetail(
                    "O(N * K)",
                    "Time Complexity: Optimal DP table state transitions.",
                    "Dynamic Programming",
                    "O(N)",
                    "Space Complexity: 1D / 2D DP array space.",
                    "Memory",
                    "Auxiliary Space: O(N)",
                    "Memory");
        };
    }

    private List<ArrayElement> createArrayState(int[] vals, int idx1, int idx2) {
        List<ArrayElement> list = new ArrayList<>();
        for (int i = 0; i < vals.length; i++) {
            String st = (i == idx1 || i == idx2) ? "active" : "default";
            list.add(new ArrayElement(i, vals[i], st));
        }
        return list;
    }

    private int[][] createDefaultDpGrid() {
        return new int[][]{
            {0, 0, 0, 0},
            {0, 1, 1, 1},
            {0, 1, 2, 2},
            {0, 1, 2, 3}
        };
    }
}
