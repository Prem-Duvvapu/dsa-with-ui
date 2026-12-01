package com.dsa.ui.approach;

import com.dsa.ui.model.DsType;
import com.dsa.ui.tracer.*;
import com.dsa.ui.tracer.wire.TraceResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import static org.junit.jupiter.api.Assertions.*;

/** Synthetic instrumentation contract, deliberately not a registered problem or solution. */
class RecursiveDpExecutionTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String SOURCE = """
            // @a start
            start();
            // @a phase
            phase();
            // @a enter
            enter();
            // @a branch
            branch();
            // @a base
            base();
            // @a combine
            combine();
            // @a hit
            hit();
            // @a done
            done();
            // @a probe
            probe();
            """;

    @Test void existingIntApiKeepsBothBoundariesCountersAndCacheBehavior() {
        var trace = run(emit -> {
            var execution = execution(emit, true, 3);
            var root = state(0); var low = state(1); var high = state(2);
            execution.start(root, "Synthetic int boundary control.");
            int answer = execution.evaluate(root, false, "Add two signed int boundaries.", () -> {
                int a = execution.evaluate(low, true, "", () -> Integer.MIN_VALUE);
                int b = execution.evaluate(high, true, "", () -> Integer.MAX_VALUE);
                assertEquals(a, execution.evaluate(low, true, "", () -> fail("known int must be reused")));
                return a + b;
            });
            assertEquals(-1, answer);
            execution.done(root, answer);
        });
        assertFinal(trace, "-1", 4, 1, 3);
        assertEquals(15, trace.getStepCount());
        assertEquals(List.of("-1", "-2147483648", "2147483647"), tableValues(trace));
        assertEquals(List.of("start", "enter", "branch", "enter", "base", "return", "enter", "base",
                "return", "enter", "cache-hit", "return", "store", "return", "done"), events(trace));
    }

    @Test void longIntermediateResultsAreStoredReusedAndAddedWithoutNarrowing() {
        var trace = arithmetic(true, InputSpec.DEFAULT_MAX_STEPS, InputSpec.DEFAULT_MAX_BYTES);
        assertFinal(trace, "7000000000", 4, 1, 3);
        assertEquals(15, trace.getStepCount());
        assertEquals(List.of("7000000000", "3000000000", "4000000000"), tableValues(trace));
        var hit = trace.getSteps().stream().filter(s -> "cache-hit".equals(s.getVariables().get("event"))).findFirst().orElseThrow();
        assertEquals("3000000000", hit.getVariables().get("value"));
        assertEquals("read", hit.getDpTable().cells().get(0).get(1).state());
        assertEquals(2, hit.getCallStack().size());
        assertEquals("ways(state=1) #4", hit.getCallStack().get(1));
        assertFalse(trace.isTruncated());
    }

    @Test void uncachedLongCallsActuallyRecomputeAndDoNotInventMemoTables() {
        var evaluations = new AtomicInteger();
        var trace = run(emit -> {
            var execution = execution(emit, false, 2);
            execution.start(state(0), "Uncached synthetic long recurrence.");
            long answer = evaluateLong(execution, state(0), false, "Evaluate the dependency twice.", () ->
                    evaluateLong(execution, state(1), true, "", () -> { evaluations.incrementAndGet(); return 3_000_000_000L; })
                    + evaluateLong(execution, state(1), true, "", () -> { evaluations.incrementAndGet(); return 3_000_000_000L; }));
            doneLong(execution, state(0), answer);
        });
        assertEquals(2, evaluations.get());
        var last = trace.getSteps().get(trace.getStepCount()-1).getVariables();
        assertEquals("6000000000", last.get("answer")); assertEquals("3", last.get("calls"));
        assertEquals("0", last.get("cacheHits")); assertEquals("3", last.get("stateEvaluations")); assertEquals("2", last.get("computedStates"));
        assertTrue(trace.getSteps().stream().allMatch(s -> s.getDpTable() == null));
        assertFalse(events(trace).contains("cache-hit"));
        assertTrue(trace.getSteps().stream().filter(s -> Set.of("base", "combine").contains(s.getVariables().get("event")))
                .allMatch(s -> s.getDescription().endsWith("No result is cached.")));
    }

    @Test void longCacheDistinguishesUnknownZeroOneNegativeAdjacentUnsafeNumbersAndExtrema() {
        long[] values = {0L, 1L, -4L, 3_000_000_000L, 4_000_000_000L,
                9_007_199_254_740_992L, 9_007_199_254_740_993L, Long.MIN_VALUE, Long.MAX_VALUE};
        var trace = run(emit -> {
            var execution = execution(emit, true, values.length + 1);
            execution.start(state(0), "Synthetic signed long cache values.");
            for (int i = 0; i < values.length; i++) {
                long expected = values[i]; var current = state(i);
                assertEquals(expected, evaluateLong(execution, current, true, "", () -> expected));
                assertEquals(expected, evaluateLong(execution, current, false, "Must not expand a known state.",
                        () -> fail("known long, including zero, must be reused")));
            }
            doneLong(execution, state(values.length - 1), Long.MAX_VALUE);
        });
        assertFinal(trace, Long.toString(Long.MAX_VALUE), 18, 9, 9);
        var expected = new ArrayList<>(Arrays.stream(values).mapToObj(Long::toString).toList()); expected.add("·");
        assertEquals(expected, tableValues(trace));
        var cells = trace.getSteps().get(trace.getStepCount()-1).getDpTable().cells().get(0);
        assertEquals("known", cells.get(0).state()); assertEquals("void", cells.get(values.length).state());
        var hits = trace.getSteps().stream().filter(s -> "cache-hit".equals(s.getVariables().get("event")))
                .map(s -> s.getVariables().get("value")).toList();
        assertEquals(expected.subList(0, values.length), hits);
    }

    @Test void intAndLongEntryPointsProduceIdenticalWithinRangeFullDeltaAndByteEstimates() throws Exception {
        var a = withinRange(false); var b = withinRange(true);
        for (String encoding : List.of("full", "delta"))
            assertEquals(JSON.valueToTree(TraceResponse.of(a, encoding)), JSON.valueToTree(TraceResponse.of(b, encoding)));
        assertEquals(a.getSteps().stream().mapToLong(StepEmitter::estimateBytes).sum(),
                b.getSteps().stream().mapToLong(StepEmitter::estimateBytes).sum());
        assertFinal(a, "-2", 4, 1, 3);
    }

    @Test void checkedIntAdapterThrowsAfterTruthfulLongReturnAndNeverPublishesAnAnswer() {
        var trace = run(emit -> {
            var execution = execution(emit, true, 1);
            execution.start(state(0), "Synthetic mixed API boundary.");
            assertEquals(3_000_000_000L, evaluateLong(execution, state(0), true, "", () -> 3_000_000_000L));
            assertThrows(ArithmeticException.class,
                    () -> execution.evaluate(state(0), true, "", () -> fail("cached long must not be recomputed")));
            assertTrue(stack(emit).isEmpty(), "checked conversion must occur after frame cleanup");
            emit.at("probe").say("The checked int caller rejected an out-of-range long.").var("event", "probe").step();
        });
        assertEquals(List.of("start", "enter", "base", "return", "enter", "cache-hit", "return", "probe"), events(trace));
        assertEquals("3000000000", trace.getSteps().get(6).getVariables().get("value"));
        assertTrue(trace.getSteps().get(6).getCallStack().isEmpty());
        assertNoAnswer(trace);
    }

    @Test void layersExclusionsCustomLabelsAndPhaseKeepTheirExistingSemantics() {
        var trace = run(emit -> {
            var execution = new RecursiveDpExecution(emit, true, 2, List.of("row=0", "row=1"),
                    List.of("col=0", "col=1", "excluded"), "layer ", "count", (r,c) -> c == 2, "Synthetic domain");
            var a = new RecursiveDpExecution.State(0, 0, 0, "a");
            var b = new RecursiveDpExecution.State(1, 0, 0, "b");
            execution.start(a, "Independent memo layers.");
            execution.note("phase", new RecursiveDpExecution.State(1, -1, -1, "phase"), "Real caller phase.");
            assertEquals(0, evaluateLong(execution, a, true, "", () -> 0));
            assertEquals(7_000_000_000L, evaluateLong(execution, b, true, "", () -> 7_000_000_000L));
            assertThrows(IllegalArgumentException.class, () -> evaluateLong(execution,
                    new RecursiveDpExecution.State(0, 0, 2, "excluded"), true, "", () -> fail("excluded state must not execute")));
            assertTrue(stack(emit).isEmpty());
            doneLong(execution, b, 7_000_000_000L);
        });
        assertFinal(trace, "7000000000", 2, 0, 2);
        var last = trace.getSteps().get(trace.getStepCount()-1);
        assertEquals("layer 1", last.getVariables().get("memoSlice"));
        assertEquals("Synthetic domain", last.getVariables().get("memoDomain"));
        assertEquals(List.of("7000000000", "·", "#"), tableValues(trace));
        assertEquals("void", last.getDpTable().cells().get(0).get(2).state());
        assertEquals("count(b) #2", trace.getSteps().get(5).getCallStack().get(0));
    }

    @Test void separateRequestLocalExecutionsDoNotReuseCachesOrCounters() {
        var trace = run(emit -> {
            var a = execution(emit, true, 1); var b = execution(emit, true, 1);
            assertEquals(3_000_000_000L, evaluateLong(a, state(0), true, "", () -> 3_000_000_000L));
            assertEquals(4_000_000_000L, evaluateLong(b, state(0), true, "", () -> 4_000_000_000L));
            doneLong(b, state(0), 4_000_000_000L);
        });
        assertFinal(trace, "4000000000", 1, 0, 1);
        assertEquals(List.of("4000000000"), tableValues(trace));
    }

    @Test void recurrenceExceptionsPropagateAndUnwindEveryFrameForBothApis() {
        for (boolean useLong : List.of(false, true)) {
            var original = new IllegalStateException("Synthetic recurrence failure");
            var invoked = new AtomicInteger();
            assertSame(original, assertThrows(IllegalStateException.class, () -> run(emit -> {
                var execution = execution(emit, true, 2);
                try {
                    if (useLong) evaluateLong(execution, state(0), false, "Descend.", () ->
                            evaluateLong(execution, state(1), true, "", () -> { invoked.incrementAndGet(); throw original; }));
                    else execution.evaluate(state(0), false, "Descend.", () ->
                            execution.evaluate(state(1), true, "", () -> { invoked.incrementAndGet(); throw original; }));
                    fail("recurrence must throw");
                } finally { assertTrue(stack(emit).isEmpty(), "all entered frames must unwind"); }
            })));
            assertEquals(1, invoked.get());
        }
    }

    @Test void everyStepAndByteCutoffTruncatesWithoutDoneAndUnwindsNestedFrames() {
        var complete = arithmetic(true, InputSpec.DEFAULT_MAX_STEPS, InputSpec.DEFAULT_MAX_BYTES);
        for (boolean useLong : List.of(false, true)) {
            for (int maxSteps = 1; maxSteps < complete.getStepCount(); maxSteps++) {
                var partial = arithmetic(useLong, maxSteps, InputSpec.DEFAULT_MAX_BYTES);
                assertTrue(partial.isTruncated()); assertEquals(maxSteps, partial.getStepCount()); assertNoAnswer(partial);
            }
            long cumulative = 0;
            for (var step : complete.getSteps()) {
                cumulative += StepEmitter.estimateBytes(step);
                var partial = arithmetic(useLong, InputSpec.DEFAULT_MAX_STEPS, cumulative - 1);
                assertTrue(partial.isTruncated()); assertNoAnswer(partial);
            }
        }
        var executed = new AtomicInteger();
        var partial = new TraceRunner().run(fixture(emit -> {
            var execution = execution(emit, true, 1);
            execution.start(state(0), "Consume the only step.");
            try { evaluateLong(execution, state(0), true, "", () -> { executed.incrementAndGet(); return 1; }); }
            finally { assertTrue(stack(emit).isEmpty()); }
        }, 1, InputSpec.DEFAULT_MAX_BYTES), Map.of());
        assertTrue(partial.isTruncated()); assertEquals(0, executed.get());
    }

    @Test void realSerializedSyntheticFixturesPreserveLongDecimalStringsInBothEncodings() throws Exception {
        long[] values = {3_000_000_000L, 4_000_000_000L, 9_007_199_254_740_992L,
                9_007_199_254_740_993L, Long.MAX_VALUE, Long.MIN_VALUE, 0, 1, -4};
        var trace = run(emit -> {
            var execution = execution(emit, true, values.length + 1);
            execution.start(state(0), "Synthetic transport fixture; this is not a registered problem.");
            long answer = evaluateLong(execution, state(0), false, "Compute exact signed long examples.", () -> {
                long total = 0;
                for (int i = 0; i < values.length; i++) {
                    long value = values[i]; var current = state(i+1);
                    long actual = evaluateLong(execution, current, true, "", () -> value);
                    assertEquals(actual, evaluateLong(execution, current, true, "", () -> fail("cached fixture value")));
                    if (i < 2) total += actual;
                }
                return total;
            });
            doneLong(execution, state(0), answer);
        });
        assertFinal(trace, "7000000000", 19, 9, 10);
        for (String encoding : List.of("full", "delta")) {
            byte[] wire = JSON.writeValueAsBytes(TraceResponse.of(trace, encoding));
            String serialized = new String(wire, java.nio.charset.StandardCharsets.UTF_8);
            for (long value : values) assertTrue(serialized.contains("\"" + value + "\""), encoding + " lost " + value);
            var response = JSON.readTree(wire); assertEquals("7000000000", response.path("steps").get(response.path("steps").size()-1).path("variables").path("answer").asText());
            String directory = System.getProperty("long.fixture.dir");
            if (directory != null) { Files.createDirectories(Path.of(directory)); Files.write(Path.of(directory).resolve("synthetic-long-"+encoding+".json"), wire); }
        }
    }

    private static ExecutionTrace withinRange(boolean useLong) {
        return run(emit -> {
            var execution = execution(emit, true, 3); execution.start(state(0), "Same typed execution.");
            if (useLong) {
                long answer = evaluateLong(execution, state(0), false, "Combine two values.", () -> {
                    long a = evaluateLong(execution, state(1), true, "", () -> 0);
                    long b = evaluateLong(execution, state(2), true, "", () -> -2);
                    assertEquals(0, evaluateLong(execution, state(1), true, "", () -> fail("cache"))); return a+b;
                }); doneLong(execution, state(0), answer);
            } else {
                int answer = execution.evaluate(state(0), false, "Combine two values.", () -> {
                    int a = execution.evaluate(state(1), true, "", () -> 0);
                    int b = execution.evaluate(state(2), true, "", () -> -2);
                    assertEquals(0, execution.evaluate(state(1), true, "", () -> fail("cache"))); return a+b;
                }); execution.done(state(0), answer);
            }
        });
    }

    private static ExecutionTrace arithmetic(boolean useLong, int maxSteps, long maxBytes) {
        return new TraceRunner().run(fixture(emit -> {
            var execution = execution(emit, true, 3); execution.start(state(0), "Synthetic arithmetic.");
            try {
                if (useLong) {
                    long answer = evaluateLong(execution, state(0), false, "Add exact long child results.", () -> {
                        long a = evaluateLong(execution, state(1), true, "", () -> 3_000_000_000L);
                        long b = evaluateLong(execution, state(2), true, "", () -> 4_000_000_000L);
                        assertEquals(a, evaluateLong(execution, state(1), true, "", () -> fail("cache"))); return a+b;
                    }); doneLong(execution, state(0), answer);
                } else {
                    // Same decimal width as the long case keeps byte-cutoff controls meaningful.
                    int answer = execution.evaluate(state(0), false, "Add exact long child results.", () -> {
                        int a = execution.evaluate(state(1), true, "", () -> 1_000_000_000);
                        int b = execution.evaluate(state(2), true, "", () -> 1_000_000_000);
                        assertEquals(a, execution.evaluate(state(1), true, "", () -> fail("cache"))); return a+b;
                    }); execution.done(state(0), answer);
                }
            } finally { assertTrue(stack(emit).isEmpty(), "budget and normal exits must unwind all frames"); }
        }, maxSteps, maxBytes), Map.of());
    }

    private static RecursiveDpExecution execution(StepEmitter emit, boolean memo, int columns) {
        return new RecursiveDpExecution(emit, memo, 1, List.of("synthetic result"),
                RecursiveDpExecution.labels("state=", columns), null, "ways");
    }
    private static RecursiveDpExecution.State state(int column) { return new RecursiveDpExecution.State(0,0,column,"state="+column); }
    private static ExecutionTrace run(Consumer<StepEmitter> body) {
        return new TraceRunner().run(fixture(body, InputSpec.DEFAULT_MAX_STEPS, InputSpec.DEFAULT_MAX_BYTES), Map.of());
    }
    private static AlgorithmTracer fixture(Consumer<StepEmitter> body, int steps, long bytes) {
        return new AlgorithmTracer() {
            public String id() { return "synthetic-long-instrumentation"; }
            public DsType dsType() { return DsType.RECURSION_TREE; }
            public InputSpec inputSpec() { return InputSpec.of(InputField.of("n", FieldType.INT).range(1, 2).defaultValue(1).build()).withMaxSteps(steps).withMaxBytes(bytes); }
            public Map<String,Object> alternateInput() { return Map.of("n",2); }
            public String annotatedCode() { return SOURCE; }
            public void run(Inputs inputs, StepEmitter emit) { body.accept(emit); }
        };
    }
    private static long evaluateLong(RecursiveDpExecution execution, RecursiveDpExecution.State state,
                                     boolean base, String choices, LongSupplier recurrence) {
        return (long) invoke(execution, "evaluateLong", new Class<?>[]{RecursiveDpExecution.State.class, boolean.class, String.class, LongSupplier.class}, state, base, choices, recurrence);
    }
    private static void doneLong(RecursiveDpExecution execution, RecursiveDpExecution.State state, long answer) {
        invoke(execution, "doneLong", new Class<?>[]{RecursiveDpExecution.State.class, long.class}, state, answer);
    }
    private static Object invoke(RecursiveDpExecution execution, String name, Class<?>[] parameters, Object... values) {
        try { return RecursiveDpExecution.class.getDeclaredMethod(name, parameters).invoke(execution, values); }
        catch (NoSuchMethodException absent) { throw new AssertionError("Missing named long API: " + name, absent); }
        catch (InvocationTargetException wrapped) {
            if (wrapped.getCause() instanceof RuntimeException runtime) throw runtime;
            if (wrapped.getCause() instanceof Error error) throw error;
            throw new AssertionError(wrapped.getCause());
        } catch (ReflectiveOperationException unexpected) { throw new AssertionError(unexpected); }
    }
    private static List<?> stack(StepEmitter emit) {
        try { var field = StepEmitter.class.getDeclaredField("callStack"); field.setAccessible(true); return (List<?>) field.get(emit); }
        catch (ReflectiveOperationException unexpected) { throw new AssertionError(unexpected); }
    }
    private static List<String> events(ExecutionTrace trace) { return trace.getSteps().stream().map(s -> s.getVariables().get("event")).toList(); }
    private static List<String> tableValues(ExecutionTrace trace) { return trace.getSteps().get(trace.getStepCount()-1).getDpTable().cells().get(0).stream().map(c -> c.value()).toList(); }
    private static void assertFinal(ExecutionTrace trace, String answer, int calls, int hits, int computed) {
        var finalStep = trace.getSteps().get(trace.getStepCount()-1); var vars = finalStep.getVariables();
        assertFalse(trace.isTruncated()); assertEquals("done", vars.get("event")); assertEquals(answer, vars.get("answer")); assertEquals(answer, vars.get("value"));
        assertEquals(Integer.toString(calls), vars.get("calls")); assertEquals(Integer.toString(hits), vars.get("cacheHits"));
        assertEquals(Integer.toString(computed), vars.get("stateEvaluations")); assertEquals(Integer.toString(computed), vars.get("computedStates"));
        assertTrue(finalStep.getCallStack().isEmpty()); assertEquals(AnnotatedCode.parse(SOURCE).resolve("done"), finalStep.getActiveLine());
    }
    private static void assertNoAnswer(ExecutionTrace trace) {
        assertTrue(trace.getSteps().stream().noneMatch(s -> "done".equals(s.getVariables().get("event")) || s.getVariables().containsKey("answer")));
    }
}
