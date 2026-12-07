package com.dsa.ui.approach;

import com.dsa.ui.model.DsType;
import com.dsa.ui.tracer.*;
import java.util.Map;

/** Real long-valued prefix counts; mismatches skip and matches add a take child. */
final class DistinctSubsequencesRecursiveTracer implements AlgorithmTracer {
    private final boolean memo;
    DistinctSubsequencesRecursiveTracer(boolean memo) { this.memo = memo; }

    @Override public String id() { return "distinct-subsequences"; }
    @Override public DsType dsType() { return DsType.RECURSION_TREE; }
    @Override public String annotatedCode() {
        return SolutionSource.read("/solutions/dp-approaches/" + id() + "/"
                + (memo ? "memoization" : "recursion") + ".java");
    }
    @Override public InputSpec inputSpec() {
        return InputSpec.of(text("source", "Source", memo ? "rabbbit" : "ababa", memo ? 10 : 6),
                text("target", "Target", memo ? "rabbit" : "aba", memo ? 9 : 10));
    }
    private InputField text(String name, String label, String value, int maximum) {
        return InputField.of(name, FieldType.STRING).label(label).length(1, maximum)
                .constraint("pattern", "[a-z]+")
                .constraint("patternHint", "Lowercase letters a-z only.")
                .help(memo ? "Up to ten source and nine target letters keeps the prefix memo trace within its budget. Null cells are unvisited; zero is a known count."
                        : "Up to six source and ten target letters keeps every actual recursive call visible. A target longer than the source honestly has zero ways.")
                .defaultValue(value).build();
    }
    @Override public Map<String, Object> alternateInput() {
        return memo ? Map.of("source", "babgbag", "target", "bag")
                : Map.of("source", "aaaaaa", "target", "aaa");
    }
    @Override public void run(Inputs input, StepEmitter emit) {
        String source = input.getString("source"), target = input.getString("target");
        var execution = new RecursiveDpExecution(emit, memo, 1,
                RecursiveDpExecution.labels("i=", source.length() + 1),
                RecursiveDpExecution.labels("j=", target.length() + 1), null, "ways");
        var root = state(source.length(), target.length());
        execution.start(root, "Count source-position selections spelling the target prefix. The empty target has one selection; a nonempty target has none from an empty source.");
        execution.doneLong(root, ways(source, target, source.length(), target.length(), execution));
    }
    private long ways(String source, String target, int i, int j, RecursiveDpExecution execution) {
        boolean base = j == 0 || i == 0;
        boolean match = !base && source.charAt(i - 1) == target.charAt(j - 1);
        String choices = match ? "Evaluate skip (i-1,j) first, then take (i-1,j-1); add both returned position-selection counts."
                : "The final characters differ: evaluate only skip (i-1,j); do not take this source position.";
        return execution.evaluateLong(state(i, j), base, choices, () -> {
            if (j == 0) return 1L;
            if (i == 0) return 0L;
            long skip = ways(source, target, i - 1, j, execution);
            long take = source.charAt(i - 1) == target.charAt(j - 1)
                    ? ways(source, target, i - 1, j - 1, execution) : 0L;
            return skip + take;
        });
    }
    private static RecursiveDpExecution.State state(int i, int j) {
        return new RecursiveDpExecution.State(0, i, j, "i=" + i + ",j=" + j);
    }
}
