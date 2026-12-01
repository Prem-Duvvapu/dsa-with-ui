package com.dsa.ui.approach;

import com.dsa.ui.catalog.ProblemCatalog;
import com.dsa.ui.tracer.TracerRegistry;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/** The existing prefix edit-distance recurrence in three evaluation strategies. */
@Component
public final class EditDistanceApproachProvider implements SolutionApproachProvider {
    private static final String ID = "edit-distance";
    private static final String STATE = "edit(i,j): minimum unit-cost insertions, deletions and replacements "
            + "to transform the source prefix of length i into the target prefix of length j. M and N are word1 and word2 lengths.";
    private static final String BASE = "An empty source needs j insertions: edit(0,j)=j. "
            + "An empty target needs i deletions: edit(i,0)=i. Only edit(0,0) is always zero.";
    private static final String RECURRENCE = "Matching final characters cost no edit, so use edit(i-1,j-1). "
            + "Otherwise take 1+min(replace edit(i-1,j-1), delete edit(i-1,j), insert edit(i,j-1)). "
            + "The result is a distance, not a reconstructed edit script.";

    @Override public List<SolutionApproach> approaches(TracerRegistry canonical, ProblemCatalog catalog) {
        var tabulation = new SolutionApproach(ID, "canonical", "Tabulation",
                "Fill source/target prefix costs in dependency order, preserving the existing solution.", true,
                ApproachComplexity.from(catalog.find(ID).orElseThrow().getProblem().getComplexity()),
                canonical.find(ID).orElseThrow())
                .withTeaching(new ApproachTeaching(STATE, BASE, RECURRENCE,
                        "Initialize the base row and column with their prefix lengths, then increase i and j. "
                                + "All three predecessors are already available; ties prefer replace, then delete, then insert.",
                        null, Map.of(), Map.of("init", BASE,
                                "match", "Copy the diagonal without adding an edit when the final characters match.",
                                "replace", RECURRENCE, "delete", RECURRENCE, "insert", RECURRENCE,
                                "done", "Read the distance for both complete words at dp[M][N].")));
        return List.of(alternative(false), alternative(true), tabulation);
    }
    private static SolutionApproach alternative(boolean memo) {
        var complexity = memo
                ? new ApproachComplexity("O((M + 1) * (N + 1))",
                    "Evaluate each reachable source/target prefix pair once, with at most three dependencies per state.",
                    "Cached prefix edit costs", "O((M + 1) * (N + 1))",
                    "The nullable prefix table plus an O(M + N) active stack; inputs and trace snapshots are excluded.",
                    "Memo table and stack", "O((M + 1) * (N + 1))", "Nullable memo table")
                : new ApproachComplexity("O(3^(M + N))",
                    "A conservative ternary-tree bound: each child shortens at least one prefix; matches use only the diagonal.",
                    "Repeated prefix calls", "O(M + N)",
                    "Only the active recursive path, without a result cache; inputs and trace snapshots are excluded.",
                    "Call stack", "O(M + N)", "No result cache");
        Map<String, String> events = memo
                ? Map.of("base", BASE, "branch", RECURRENCE,
                    "store", "Store the distance for this exact prefix pair, including known zero and nonzero base costs.",
                    "cache-hit", "Reuse a known distance without children. Null alone means uncomputed; zero is a valid known distance.")
                : Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Use the diagonal for a match, or add one to the smallest of the three returned mismatch costs.");
        Map<String, String> anchors = memo
                ? Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Store and return the computed prefix edit cost.",
                    "hit", "Return the cached prefix edit cost, including zero.")
                : Map.of("base", BASE, "branch", RECURRENCE,
                    "combine", "Return the computed prefix edit cost without caching it.");
        var teaching = new ApproachTeaching(STATE, BASE, RECURRENCE,
                "Evaluate replace first, then delete, then insert on a mismatch; evaluate only the diagonal on a match. "
                        + (memo ? "Reuse the complete (i,j) prefix key." : "Expand each actual repeated call."),
                memo ? "(i,j) for these fixed words; null is unknown, zero and positive edit costs are known values." : null,
                events, anchors);
        return new SolutionApproach(ID, memo ? "memoization" : "recursion",
                memo ? "Memoization" : "Recursion",
                memo ? "Reuse prefix edit costs, including zero and nonzero base costs."
                        : "Explore the three real mismatch choices and see repeated prefix states.",
                false, complexity, new EditDistanceRecursiveTracer(memo)).withTeaching(teaching);
    }
}
