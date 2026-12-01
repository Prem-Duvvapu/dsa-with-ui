package com.dsa.ui.approach;

import com.dsa.ui.model.DsType;
import com.dsa.ui.tracer.*;
import java.util.Map;

/** Actual prefix edit costs, with three ordered dependencies on every mismatch. */
final class EditDistanceRecursiveTracer implements AlgorithmTracer {
    private final boolean memo;
    EditDistanceRecursiveTracer(boolean memo) { this.memo = memo; }

    @Override public String id() { return "edit-distance"; }
    @Override public DsType dsType() { return DsType.RECURSION_TREE; }
    @Override public String annotatedCode() {
        return SolutionSource.read("/solutions/dp-approaches/" + id() + "/"
                + (memo ? "memoization" : "recursion") + ".java");
    }
    @Override public InputSpec inputSpec() {
        return InputSpec.of(text("word1", "Word 1 (source)", memo ? "horse" : "cat"),
                text("word2", "Word 2 (target)", memo ? "ros" : "cut"));
    }
    private InputField text(String name, String label, String value) {
        return InputField.of(name, FieldType.STRING).label(label).length(1, memo ? 7 : 3)
                .constraint("pattern", "[a-z]+")
                .constraint("patternHint", "Lowercase letters a-z only.")
                .help(memo ? "Up to seven lowercase letters per word keeps the prefix memo trace within its budget; unvisited cells stay unknown."
                        : "Up to three lowercase letters per word keeps every actual recursive call visible. Select Memoization for longer words.")
                .defaultValue(value).build();
    }
    @Override public Map<String, Object> alternateInput() {
        return memo ? Map.of("word1", "kitten", "word2", "sitting")
                : Map.of("word1", "abc", "word2", "xyz");
    }
    @Override public void run(Inputs input, StepEmitter emit) {
        String first = input.getString("word1"), second = input.getString("word2");
        var execution = new RecursiveDpExecution(emit, memo, 1,
                RecursiveDpExecution.labels("i=", first.length() + 1),
                RecursiveDpExecution.labels("j=", second.length() + 1), null, "edit");
        var root = state(first.length(), second.length());
        execution.start(root, "Transform the source prefix into the target prefix. Empty prefixes cost one insertion or deletion per remaining character; matches cost no edit.");
        execution.done(root, edit(first, second, first.length(), second.length(), execution));
    }
    private int edit(String first, String second, int i, int j, RecursiveDpExecution execution) {
        boolean base = i == 0 || j == 0;
        boolean match = !base && first.charAt(i - 1) == second.charAt(j - 1);
        String choices = match ? "Equal final characters cost no edit: evaluate only the diagonal (i-1,j-1)."
                : "Evaluate replace (i-1,j-1), then delete (i-1,j), then insert (i,j-1); return one plus their minimum.";
        return execution.evaluate(state(i, j), base, choices, () -> {
            if (i == 0 || j == 0) return i == 0 ? j : i;
            if (first.charAt(i - 1) == second.charAt(j - 1)) {
                return edit(first, second, i - 1, j - 1, execution);
            }
            int replace = edit(first, second, i - 1, j - 1, execution);
            int delete = edit(first, second, i - 1, j, execution);
            int insert = edit(first, second, i, j - 1, execution);
            return 1 + Math.min(replace, Math.min(delete, insert));
        });
    }
    private static RecursiveDpExecution.State state(int i, int j) {
        return new RecursiveDpExecution.State(0, i, j, "i=" + i + ",j=" + j);
    }
}
