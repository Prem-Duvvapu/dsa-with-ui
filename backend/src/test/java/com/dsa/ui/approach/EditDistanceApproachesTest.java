package com.dsa.ui.approach;

import com.dsa.ui.catalog.ProblemCatalog;
import com.dsa.ui.model.DsType;
import com.dsa.ui.tracer.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
class EditDistanceApproachesTest {
    private static final String ID = "edit-distance";
    private static final String ENDPOINT = "/api/problems/" + ID;
    private static final List<String> FORMS = List.of("recursion", "memoization", "canonical");
    private static final AtomicInteger CLIENTS = new AtomicInteger();
    private final ObjectMapper json = new ObjectMapper();
    @Autowired SolutionApproachRegistry approaches;
    @Autowired TracerRegistry canonical;
    @Autowired ProblemCatalog catalog;
    @Autowired TraceRunner runner;
    @Autowired MockMvc http;
    @TempDir Path temporary;

    @Test void registrationPreservesCanonicalAndAddsTwoRealAlternatives() throws Exception {
        assertEquals(Set.of("recursion", "memoization", "canonical"),
                approaches.available(ID).stream().map(SolutionApproach::id).collect(Collectors.toSet()));
        assertSame(canonical.find(ID).orElseThrow(), approaches.resolve(ID, null).tracer());
        assertEquals("Tabulation", approaches.resolve(ID, null).label());
        assertEquals(Set.of("init", "match", "replace", "delete", "insert", "done"),
                AnnotatedCode.parse(tracer("canonical").annotatedCode()).getAnchors().keySet());
        for (String form : FORMS) {
            var selected = approaches.resolve(ID, form);
            assertEquals(ID, selected.tracer().id());
            assertEquals(form.equals("canonical") ? DsType.DP_TABLE : DsType.RECURSION_TREE, selected.tracer().dsType());
            assertNotNull(selected.teaching());
            assertTrue(selected.teaching().state().contains("prefix"));
            var detail = json.readTree(request(get(ENDPOINT).param("approach", form), 200));
            assertEquals(3, detail.path("approaches").size());
            assertEquals(wire(selected.tracer().inputSpec()), detail.path("inputSpec"));
            assertEquals(AnnotatedCode.parse(selected.tracer().annotatedCode()).getDisplayCode(),detail.path("javaCode").asText());
        }
    }

    @Test void canonicalMetadataDescribesTheActualRectangularTable() throws Exception {
        var complexity = catalog.find(ID).orElseThrow().getProblem().getComplexity();
        assertEquals("O(M * N)", complexity.getTimeComplexity());
        assertEquals("O(M * N)", complexity.getSpaceComplexity());
        assertTrue(complexity.getTimeExplanation().contains("(M+1)*(N+1)"));
        assertTrue(complexity.getSpaceExplanation().contains("(M+1)"));
        assertTrue(complexity.getSpaceExplanation().contains("(N+1)"));
        assertTrue(complexity.getSpaceExplanation().contains("O(1)"));
        assertEquals(wire(complexity), wire(approaches.resolve(ID, null).complexity()));
        for (var query : List.of(get(ENDPOINT), get(ENDPOINT).param("approach", "canonical"))) {
            var detail = json.readTree(request(query, 200));
            assertEquals(wire(complexity), detail.path("complexity"));
            var nested = new ArrayList<JsonNode>();
            detail.path("approaches").forEach(a -> { if ("canonical".equals(a.path("id").asText())) nested.add(a); });
            assertEquals(1, nested.size());
            assertEquals(wire(complexity), nested.get(0).path("complexity"));
        }
    }

    @Test void specsPreserveCanonicalAndDeclareUnclippedOwnExamplesAndBothBudgets() throws Exception {
        for (String form : FORMS) {
            var actual=tracer(form);var spec=actual.inputSpec();int maximum=cap(form);
            assertEquals(List.of("word1","word2"),spec.getFields().stream().map(InputField::getName).toList());
            for(String name:List.of("word1","word2")) {
                var field=spec.field(name);assertEquals(FieldType.STRING,field.getType());
                assertEquals(name.equals("word1")?"Word 1 (source)":"Word 2 (target)",field.getLabel());
                assertEquals(Map.of("minLength",1,"maxLength",maximum,"pattern","[a-z]+","patternHint","Lowercase letters a-z only."),field.getConstraints());
            }
            assertEquals(defaults(form),InputValidator.defaults(spec).asMap());
            assertEquals(alternate(form),actual.alternateInput());
            assertEquals(InputSpec.DEFAULT_MAX_STEPS,spec.getMaxSteps());assertEquals(InputSpec.DEFAULT_MAX_BYTES,spec.getMaxBytes());
            assertEquals(wire(spec),json.readTree(request(get(ENDPOINT+"/input-spec").param("approach",form),200)));
        }
        assertTrue(assertThrows(InputValidationException.class,()->runner.run(tracer("recursion"),defaults("canonical"))).getFieldErrors().containsKey("word1"));
        var rejected=assertThrows(InputValidationException.class,()->runner.run(tracer("memoization"),alternate("canonical")));
        assertTrue(rejected.getFieldErrors().containsKey("word1"));assertTrue(rejected.getFieldErrors().containsKey("word2"));
        var summaries=json.readTree(request(get("/api/problems"),200));int found=0;
        for(var summary:summaries)if(ID.equals(summary.path("id").asText())) {
            found++;assertEquals(wire(tracer("canonical").inputSpec()),summary.path("inputSpec"));
            assertEquals("DpTable",summary.path("dsType").asText());
        }
        assertEquals(1,found);
    }

    @Test void displayedSourcesAndRuntimeAgreeWithIndependentOrderedAlignments() throws Exception {
        for(String form:FORMS) {
            String display=AnnotatedCode.parse(tracer(form).annotatedCode()).getDisplayCode();
            // Canonical is already a complete method. Add only its enclosing class;
            // both alternatives are complete standalone Solution classes as displayed.
            assertEquals(!form.equals("canonical"),display.contains("public class Solution"));
            String compilation=form.equals("canonical")?"public class Solution {\n"+display+"\n}\n":display;
            Path directory=Files.createTempDirectory(temporary,"edit"),file=directory.resolve("Solution.java");Files.writeString(file,compilation);
            var errors=new ByteArrayOutputStream();
            assertEquals(0,ToolProvider.getSystemJavaCompiler().run(null,null,errors,"--release","17","-classpath",directory.toString(),"-d",directory.toString(),file.toString()),errors::toString);
            try(var loader=new URLClassLoader(new java.net.URL[]{directory.toUri().toURL()},ClassLoader.getPlatformClassLoader())) {
                var type=loader.loadClass("Solution");var method=type.getMethod("minDistance",String.class,String.class);
                assertEquals(int.class,method.getReturnType());Object instance=type.getConstructor().newInstance();
                for(var supplied:probes(form)) {
                    int expected=distanceOracle(word1(supplied),word2(supplied));assertAnswer(form,supplied);
                    assertEquals(expected,((Number)method.invoke(instance,word1(supplied),word2(supplied))).intValue(),form+supplied);
                }
                for(var supplied:List.of(input("",""),input("","abc"),input("abc",""),input("kitten","sitting")))
                    assertEquals(distanceOracle(word1(supplied),word2(supplied)),((Number)method.invoke(instance,word1(supplied),word2(supplied))).intValue());
            }
        }
    }

    @Test void orderedAlignmentOracleAgreesWithExplicitEditOperationBfsForSmallWords() {
        var words=new ArrayList<String>();words.add("");words.addAll(binaryWords(2));
        for(String a:words)for(String b:words)assertEquals(editBfs(a,b),distanceOracle(a,b),a+" -> "+b);
    }

    @Test void realCallsHaveNonzeroBasesThreeOrderedMismatchChildrenAndKnownZeroCaches() {
        for(String form:List.of("recursion","memoization")) {
            var reached=new HashSet<Integer>();
            for(var supplied:List.of(input("aaa","aaa"),input("aaa","bbb"),input("aba","aca"),input("abc","bca"),input("a","abc"),input("abc","a")))
                checkCalls(form,supplied).getSteps().forEach(step->reached.add(step.getActiveLine()));
            assertEquals(new HashSet<>(AnnotatedCode.parse(tracer(form).annotatedCode()).getAnchors().values()),reached);
        }
        var zero=checkCalls("memoization",input("aba","aca"));
        assertTrue(zero.getSteps().stream().anyMatch(step->"cache-hit".equals(step.getVariables().get("event"))&&"0".equals(step.getVariables().get("value"))));
        var disjoint=checkCalls("memoization",input("aaa","bbb"));
        assertTrue(disjoint.getSteps().stream().anyMatch(step->"cache-hit".equals(step.getVariables().get("event"))
                &&Integer.parseInt(step.getVariables().get("value"))>0
                &&(step.getVariables().get("state").startsWith("i=0,")||step.getVariables().get("state").endsWith(",j=0"))));
        var diagonal=checkCalls("memoization",input("aaaaaaa","aaaaaaa"));assertEquals("8",last(diagonal).get("computedStates"));
        var unknown=diagonal.getSteps().get(diagonal.getStepCount()-1).getDpTable().cells().get(0).get(1);
        assertEquals("·",unknown.value());assertEquals("void",unknown.state());
    }

    @Test void measuredThreeWayMaximaCompleteUnderBothOriginalBudgetsAndEncodings() throws Exception {
        for(String form:List.of("recursion","memoization")) {
            boolean memo=form.equals("memoization");int n=cap(form);var supplied=input("a".repeat(n),"b".repeat(n));
            var trace=checkCalls(form,supplied);assertEquals(memo?"148":"94",last(trace).get("calls"));
            assertEquals(memo?495:315,trace.getStepCount());
            if(memo){assertEquals("64",last(trace).get("computedStates"));assertEquals("84",last(trace).get("cacheHits"));}
            assertTrue(Integer.parseInt(last(trace).get("calls"))<220);assertTrue(trace.getSteps().stream().mapToLong(StepEmitter::estimateBytes).sum()<InputSpec.DEFAULT_MAX_BYTES);
            byte[] fullBytes=execute(form,"full",supplied),deltaBytes=execute(form,"delta",supplied);
            assertTrue(fullBytes.length<InputSpec.DEFAULT_MAX_BYTES,"full bytes="+fullBytes.length);assertTrue(deltaBytes.length<InputSpec.DEFAULT_MAX_BYTES,"delta bytes="+deltaBytes.length);
            var full=json.readTree(fullBytes);var delta=json.readTree(deltaBytes);
            for(var body:List.of(full,delta))assertWire(body,form,supplied,trace.getStepCount());
            assertEquals(full.path("steps"),decode(delta.path("steps"),full.path("steps")));
        }
    }

    @Test void detailDefaultCustomNestedAndBothEncodingsKeepTheSameExecutableMetadata() throws Exception {
        for(String form:FORMS) {
            var detail=json.readTree(request(get(ENDPOINT).param("approach",form),200));var selected=approaches.resolve(ID,form);
            assertEquals(wire(selected.complexity()),detail.path("complexity"));
            for(var nested:detail.path("approaches")) {
                var definition=approaches.resolve(ID,nested.path("id").asText());
                assertEquals(wire(definition.complexity()),nested.path("complexity"));assertEquals(wire(definition.tracer().inputSpec()),nested.path("inputSpec"));
            }
            for(String encoding:List.of("full","delta")) {
                for(var supplied:List.of(defaults(form),alternate(form),input("a".repeat(cap(form)),"b".repeat(cap(form))))) {
                    var trace=runner.run(tracer(form),supplied);var body=json.readTree(execute(form,encoding,supplied));
                    assertWire(body,form,supplied,trace.getStepCount());assertEquals(detail.path("complexity"),body.path("complexity"));
                }
                var defaultBody=json.readTree(request(get(ENDPOINT+"/execute").param("approach",form).param("encoding",encoding),200));
                assertWire(defaultBody,form,defaults(form),runner.runDefaults(tracer(form)).getStepCount());assertEquals(detail.path("complexity"),defaultBody.path("complexity"));
            }
        }
    }

    @Test void invalidFieldsAndUnknownApproachesNeverPublishSteps() throws Exception {
        for(String form:FORMS) {
            for(String field:List.of("word1","word2"))for(String bad:List.of("","A","a1","a ","a".repeat(cap(form)+1))) {
                var supplied=new HashMap<String,Object>(input("abc","abc"));supplied.put(field,bad);
                assertTrue(assertThrows(InputValidationException.class,()->runner.run(tracer(form),supplied)).getFieldErrors().containsKey(field));
                for(String encoding:List.of("full","delta")) {
                    var body=json.readTree(request(post(ENDPOINT+"/execute").param("approach",form).param("encoding",encoding)
                            .contentType("application/json").content(json.writeValueAsString(supplied)),400));
                    assertTrue(body.path("fieldErrors").path(field).isTextual());assertFalse(body.has("steps"));
                }
            }
            var extra=new HashMap<>(input("abc","abc"));extra.put("invented",1);
            assertThrows(InputValidationException.class,()->runner.run(tracer(form),extra));
            assertFalse(json.readTree(request(post(ENDPOINT+"/execute").param("approach",form).contentType("application/json").content(json.writeValueAsString(extra)),400)).has("steps"));
        }
        for(var query:List.of(get(ENDPOINT),get(ENDPOINT+"/execute"),get(ENDPOINT+"/input-spec"),post(ENDPOINT+"/execute").contentType("application/json").content("{}"))) {
            var body=json.readTree(request(query.param("approach","invented"),400));assertEquals("unavailable_approach",body.path("error").asText());assertFalse(body.has("steps"));
        }
    }

    @Test void eitherEmitterCeilingTruncatesBeforeDoneOrAnswer() {
        for(String form:FORMS) {
            var actual=tracer(form);
            for(var spec:List.of(actual.inputSpec().withMaxSteps(3),actual.inputSpec().withMaxBytes(1))) {
                AlgorithmTracer tiny=new AlgorithmTracer() {
                    public String id(){return actual.id();}public DsType dsType(){return actual.dsType();}
                    public InputSpec inputSpec(){return spec;}public Map<String,Object> alternateInput(){return actual.alternateInput();}
                    public String annotatedCode(){return actual.annotatedCode();}public void run(Inputs in,StepEmitter emit){actual.run(in,emit);}
                };
                var trace=runner.runDefaults(tiny);assertTrue(trace.isTruncated());assertEquals(spec.getMaxBytes()==1?0:3,trace.getStepCount());
                for(var step:trace.getSteps()){assertFalse(step.getVariables().containsKey("answer"));assertNotEquals(trace.getAnchors().get("done").intValue(),step.getActiveLine());}
            }
        }
    }

    private static final class Call {
        final int i, j;
        boolean hit;
        final List<Integer> children = new ArrayList<>();
        Call(int i, int j) { this.i = i; this.j = j; }
        String key() { return i + "," + j; }
    }

    private ExecutionTrace checkCalls(String form, Map<String,Object> supplied) {
        var trace = assertAnswer(form, supplied); boolean memo = form.equals("memoization");
        String a = word1(supplied), b = word2(supplied);
        var code = AnnotatedCode.parse(tracer(form).annotatedCode());
        var active = new ArrayList<Integer>(); var calls = new HashMap<Integer,Call>();
        var known = new HashMap<String,Integer>(); var expectedValues = new HashMap<String,Integer>();
        for (int i=0;i<=a.length();i++) for (int j=0;j<=b.length();j++) {
            expectedValues.put(i+","+j, distanceOracle(a.substring(0,i), b.substring(0,j)));
        }
        int entered=0,hits=0,evaluations=0; var computed = new HashSet<String>();
        for (var step : trace.getSteps()) {
            assertTrue(step.getDescription().length()<=256);
            assertTrue(step.getDescription().chars().allMatch(ch -> ch>=32 && ch<127));
            var vars = step.getVariables(); String event = vars.get("event");
            var state = java.util.regex.Pattern.compile("i=(\\d+),j=(\\d+)").matcher(vars.get("state"));
            assertTrue(state.matches());
            int i=Integer.parseInt(state.group(1)),j=Integer.parseInt(state.group(2));
            int id=vars.containsKey("callId")?Integer.parseInt(vars.get("callId")):-1;
            if (event.equals("enter")) {
                assertEquals(++entered,id); var call=new Call(i,j); calls.put(id,call);
                if(!active.isEmpty())calls.get(active.get(active.size()-1)).children.add(id);
                active.add(id);
            } else if(event.equals("cache-hit")) {
                assertTrue(memo); assertEquals(known.get(i+","+j),Integer.valueOf(vars.get("value")));
                calls.get(id).hit=true; hits++;
            } else if(Set.of("base","store","combine").contains(event)) {
                int expected=expectedValues.get(i+","+j); assertEquals(String.valueOf(expected),vars.get("value"));
                if(memo)assertNull(known.putIfAbsent(i+","+j,expected),"Each memo state computes once");
                computed.add(i+","+j); evaluations++;
            } else if(event.equals("return")) {
                assertEquals(Integer.valueOf(id),active.remove(active.size()-1));
                assertEquals(String.valueOf(expectedValues.get(i+","+j)),vars.get("value"));
            }
            assertEquals(active.size(),step.getCallStack().size(),event);
            for(int depth=0;depth<active.size();depth++) {
                int callId=active.get(depth);var call=calls.get(callId);
                assertEquals("edit(i="+call.i+",j="+call.j+") #"+callId,step.getCallStack().get(depth));
            }
            assertEquals(String.valueOf(entered),vars.get("calls")); assertEquals(String.valueOf(hits),vars.get("cacheHits"));
            assertEquals(String.valueOf(evaluations),vars.get("stateEvaluations")); assertEquals(String.valueOf(computed.size()),vars.get("computedStates"));
            String anchor=switch(event) {
                case "store","combine" -> "combine";
                case "cache-hit" -> "hit";
                case "return" -> calls.get(id).hit?"hit":i==0||j==0?"base":"combine";
                default -> event;
            };
            assertEquals(code.resolve(anchor),step.getActiveLine());
            if(memo) {
                var table=step.getDpTable(); assertNotNull(table);
                assertEquals(RecursiveDpExecution.labels("i=",a.length()+1),table.rowLabels());
                assertEquals(RecursiveDpExecution.labels("j=",b.length()+1),table.colLabels());
                for(int r=0;r<=a.length();r++)for(int c=0;c<=b.length();c++) {
                    var cell=table.cells().get(r).get(c);Integer value=known.get(r+","+c);
                    assertEquals(value==null?"·":String.valueOf(value),cell.value());
                    if(value==null)assertEquals("void",cell.state());
                }
            } else assertNull(step.getDpTable());
        }
        assertTrue(active.isEmpty());
        for(var call:calls.values()) {
            var expected=new ArrayList<String>();
            if(!call.hit&&call.i>0&&call.j>0) {
                if(a.charAt(call.i-1)==b.charAt(call.j-1))expected.add((call.i-1)+","+(call.j-1));
                else { expected.add((call.i-1)+","+(call.j-1));expected.add((call.i-1)+","+call.j);expected.add(call.i+","+(call.j-1)); }
            }
            assertEquals(expected,call.children.stream().map(child->calls.get(child).key()).toList());
        }
        return trace;
    }

    private void assertWire(JsonNode body,String form,Map<String,Object> supplied,int steps) throws Exception {
        var actual=tracer(form);var code=AnnotatedCode.parse(actual.annotatedCode());
        assertEquals(ID,body.path("problemId").asText()); assertEquals(form,body.path("approachId").asText());
        assertEquals(actual.dsType().wireValue(),body.path("dsType").asText());
        assertEquals(code.getDisplayCode(),body.path("code").asText()); assertEquals(wire(code.getAnchors()),body.path("anchors"));
        assertEquals(wire(approaches.resolve(ID,form).complexity()),body.path("complexity"));
        assertEquals(wire(supplied),body.path("resolvedInput"));assertFalse(body.path("truncated").asBoolean());
        assertEquals(steps,body.path("stepCount").asInt());
        assertEquals(InputSpec.DEFAULT_MAX_STEPS,body.path("maxSteps").asInt()); assertEquals(InputSpec.DEFAULT_MAX_BYTES,body.path("maxBytes").asLong());
    }

    private ExecutionTrace assertAnswer(String form,Map<String,Object> supplied) {
        var trace=runner.run(tracer(form),supplied);assertFalse(trace.isTruncated());assertEquals(supplied,trace.getResolvedInput());
        assertEquals(String.valueOf(distanceOracle(word1(supplied),word2(supplied))),last(trace).get("answer"));
        assertTrue(trace.getSteps().get(trace.getStepCount()-1).getCallStack().isEmpty());return trace;
    }
    private AlgorithmTracer tracer(String form) { return approaches.resolve(ID,form).tracer(); }
    private static Map<String,String> last(ExecutionTrace trace) { return trace.getSteps().get(trace.getStepCount()-1).getVariables(); }
    private static String word1(Map<String,Object> input) { return (String)input.get("word1"); }
    private static String word2(Map<String,Object> input) { return (String)input.get("word2"); }
    private static Map<String,Object> input(String a,String b) { return Map.of("word1",a,"word2",b); }
    private static int cap(String form) { return form.equals("canonical")?14:form.equals("memoization")?7:3; }
    private static Map<String,Object> defaults(String form) { return form.equals("recursion")?input("cat","cut"):input("horse","ros"); }
    private static Map<String,Object> alternate(String form) { return form.equals("recursion")?input("abc","xyz"):form.equals("memoization")?input("kitten","sitting"):input("intention","execution"); }

    /** Enumerate ordered alignments. Unpaired characters cost1; paired mismatches cost1.
     * This minimizes over index subsets rather than using the traced prefix recurrence. */
    private static int distanceOracle(String a,String b) {
        if(a.isEmpty()||b.isEmpty())return a.length()+b.length();
        if(a.equals(b))return 0;
        int m=a.length(),n=b.length(),best=Math.max(m,n);
        if(a.chars().noneMatch(ch->b.indexOf(ch)>=0))return best;
        for(int paired=Math.min(m,n);paired>=0;paired--) {
            int base=m+n-2*paired;if(base>=best)break;
            for(int left=0;left<(1<<m);left++)if(Integer.bitCount(left)==paired)
                for(int right=0;right<(1<<n);right++)if(Integer.bitCount(right)==paired) {
                    int l=left,r=right,cost=base;
                    while(l!=0&&cost<best) {
                        int i=Integer.numberOfTrailingZeros(l),j=Integer.numberOfTrailingZeros(r);
                        if(a.charAt(i)!=b.charAt(j))cost++;l&=l-1;r&=r-1;
                    }
                    if(l==0)best=Math.min(best,cost);
                }
        }
        return best;
    }
    private static int editBfs(String source,String target) {
        if(source.equals(target))return 0;
        var seen=new HashSet<String>();var queue=new ArrayDeque<String>();seen.add(source);queue.add(source);
        for(int distance=1;distance<=Math.max(source.length(),target.length());distance++) {
            int size=queue.size();
            for(int state=0;state<size;state++) {
                String current=queue.remove();var next=new ArrayList<String>();
                for(int i=0;i<current.length();i++) {
                    next.add(current.substring(0,i)+current.substring(i+1));
                    for(char c:new char[]{'a','b'})next.add(current.substring(0,i)+c+current.substring(i+1));
                }
                for(int i=0;i<=current.length();i++)for(char c:new char[]{'a','b'})next.add(current.substring(0,i)+c+current.substring(i));
                for(String candidate:next){if(candidate.equals(target))return distance;if(seen.add(candidate))queue.add(candidate);}
            }
        }
        throw new AssertionError("Independent BFS did not find target");
    }
    private static List<String> binaryWords(int cap) {
        var words=new ArrayList<String>();
        for(int n=1;n<=cap;n++)for(int mask=0;mask<(1<<n);mask++) {
            var value=new StringBuilder();for(int i=0;i<n;i++)value.append((mask&(1<<i))==0?'a':'b');words.add(value.toString());
        }
        return words;
    }
    private static List<Map<String,Object>> probes(String form) {
        var values=new LinkedHashSet<Map<String,Object>>();
        for(String a:binaryWords(3))for(String b:binaryWords(3))values.add(input(a,b));
        values.add(defaults(form));values.add(alternate(form));
        values.addAll(List.of(input("aba","aca"),input("abc","xyz"),input("abc","bca"),input("a","abc"),input("abc","a")));
        var random=new Random(73130);int limit=form.equals("recursion")?3:7;
        for(int sample=0;sample<30;sample++) {
            var a=new StringBuilder();var b=new StringBuilder();int m=1+random.nextInt(limit),n=1+random.nextInt(limit);
            for(int i=0;i<m;i++)a.append((char)('a'+random.nextInt(4)));for(int j=0;j<n;j++)b.append((char)('a'+random.nextInt(4)));
            values.add(input(a.toString(),b.toString()));
        }
        if(!form.equals("recursion"))values.addAll(List.of(input("aaaaaaa","bbbbbbb"),input("aaaaaaa","aaaaaaa")));
        if(form.equals("canonical"))values.addAll(List.of(input("a".repeat(14),"b".repeat(14)),input("a".repeat(14),"a".repeat(14)),input("abcdefghijklm","abcdefghijklmn"),input("a","a".repeat(14)),input("a".repeat(14),"a")));
        return new ArrayList<>(values);
    }
    private JsonNode wire(Object value) throws Exception { return json.readTree(json.writeValueAsBytes(value)); }
    private byte[] execute(String form,String encoding,Map<String,Object> input) throws Exception {
        return request(post(ENDPOINT+"/execute").param("approach",form).param("encoding",encoding)
                .contentType("application/json").content(json.writeValueAsString(input)),200);
    }
    private byte[] request(MockHttpServletRequestBuilder request,int expectedStatus) throws Exception {
        String client="edit-approach-"+CLIENTS.incrementAndGet();
        var result=http.perform(request.with(r->{r.setRemoteAddr(client);return r;})).andReturn();
        assertEquals(client,result.getRequest().getRemoteAddr());
        assertEquals(expectedStatus,result.getResponse().getStatus(),result.getResponse().getContentAsString());
        return result.getResponse().getContentAsByteArray();
    }
    private JsonNode decode(JsonNode deltas,JsonNode full) {
        var result=json.createArrayNode();ObjectNode snapshot=json.createObjectNode();var fields=new HashSet<String>();
        for(var step:full)step.fieldNames().forEachRemaining(fields::add);
        for(var delta:deltas) {
            if(delta.path("keyframe").asBoolean()){snapshot=json.createObjectNode();for(String field:fields)snapshot.set(field,NullNode.instance);}
            var entries=delta.fields();while(entries.hasNext()){var entry=entries.next();if(!entry.getKey().equals("keyframe"))snapshot.set(entry.getKey(),entry.getValue());}
            result.add(snapshot.deepCopy());
        }
        return result;
    }
}
