package com.dsa.ui.approach;

import com.dsa.ui.catalog.ProblemCatalog;
import com.dsa.ui.tracer.TracerRegistry;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/** Count source-position selections with one shared prefix recurrence in three orders. */
@Component
public final class DistinctSubsequencesApproachProvider implements SolutionApproachProvider {
    private static final String ID = "distinct-subsequences";
    private static final String STATE = "ways(i,j): the number of source-position selections in the first i source characters "
            + "that spell the target prefix of length j. M and N are the source and target lengths.";
    private static final String BASE = "ways(i,0)=1, including ways(0,0): choose no positions for the empty target. "
            + "ways(0,j)=0 for j>0: an empty source cannot spell a nonempty target.";
    private static final String RECURRENCE = "Always skip the final source character: ways(i-1,j). "
            + "If the final characters match, also add ways(i-1,j-1) for selections taking that position. "
            + "A mismatch has only the skip dependency. Count index selections, not distinct resulting texts.";

    @Override public List<SolutionApproach> approaches(TracerRegistry canonical, ProblemCatalog catalog) {
        var tabulation = new SolutionApproach(ID, "canonical", "Tabulation",
                "Fill prefix counts in dependency order, preserving the existing full-table solution.", true,
                ApproachComplexity.from(catalog.find(ID).orElseThrow().getProblem().getComplexity()),
                canonical.find(ID).orElseThrow())
                .withTeaching(new ApproachTeaching(STATE, BASE, RECURRENCE,
                        "Seed the empty-target column with ones and the remaining empty-source row with zeros, "
                                + "then increase i and j. Read the previous-row skip count before adding a matching diagonal count.",
                        null, Map.of(), Map.of("init", BASE, "fill", RECURRENCE,
                                "done", "Read the number of selections spelling the full target at dp[M][N].")));
        return List.of(alternative(false), alternative(true), tabulation);
    }

    private static SolutionApproach alternative(boolean memo) {
        var complexity = memo
                ? new ApproachComplexity("O((M + 1) * (N + 1))",
                    "Each reachable prefix pair is evaluated once, with at most two dependencies.",
                    "Reuse prefix counts", "O((M + 1) * (N + 1))",
                    "A nullable prefix-count table plus an O(M + 1) active stack; inputs and animation snapshots are excluded.",
                    "Memo table and stack", "O((M + 1) * (N + 1))", "Nullable long-count table")
                : new ApproachComplexity("O(2^M)",
                    "A binary-tree upper bound in source length M: every child removes one source character; mismatches remove a branch.",
                    "Repeated prefix calls", "O(M + 1)",
                    "Only the active source-prefix path, without a cache; inputs and animation snapshots are excluded.",
                    "Call stack", "O(M + 1)", "No result cache");
        Map<String, String> events = memo
                ? Map.of("base", BASE, "branch", RECURRENCE,
                    "store", "Store this exact prefix count, including known zero and one; null alone means uncomputed.",
                    "cache-hit", "Reuse a known long count without expanding its children, including zero-count states.")
                : Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Add the skip count and, only on a character match, the take-diagonal count.");
        Map<String, String> anchors = memo
                ? Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Store and return the sum of the actual returned dependencies.",
                    "hit", "Return the known prefix count, including zero or one.")
                : Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Return the sum of the actual dependencies without caching it.");
        var teaching = new ApproachTeaching(STATE, BASE, RECURRENCE,
                "Evaluate skip (i-1,j) first, then take (i-1,j-1) only when the final characters match. "
                        + (memo ? "Reuse each complete (i,j) key for these fixed strings." : "Expand every genuine repeated call."),
                memo ? "(i,j) for these fixed strings; null is unknown, zero and one are known counts." : null,
                events, anchors);
        return new SolutionApproach(ID, memo ? "memoization" : "recursion",
                memo ? "Memoization" : "Recursion",
                memo ? "Reuse long prefix counts, including the zero and one base cases."
                        : "Explore skip/take position choices and see the repeated prefix states.",
                false, complexity, new DistinctSubsequencesRecursiveTracer(memo)).withTeaching(teaching);
    }
}
