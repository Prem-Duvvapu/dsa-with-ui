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
class DistinctSubsequencesApproachesTest {
    private static final String ID = "distinct-subsequences";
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
        assertEquals(Set.of("init", "fill", "done"),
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

    @Test void authoredStatementRetainsTheVerifiedFinalAnswerFitConstraint() throws Exception {
        var constraints=json.readTree(request(get(ENDPOINT),200)).path("constraints");
        var texts=new ArrayList<String>();constraints.forEach(value->texts.add(value.asText()));
        assertTrue(texts.contains("The final answer fits in a 32-bit signed integer."),texts::toString);
    }

    @Test void specsPreserveCanonicalAndDeclareUnclippedOwnExamplesAndBothBudgets() throws Exception {
        for(String form:FORMS) {
            var actual=tracer(form);var spec=actual.inputSpec();
            assertEquals(List.of("source","target"),spec.getFields().stream().map(InputField::getName).toList());
            for(String name:List.of("source","target")) {
                var field=spec.field(name);assertEquals(FieldType.STRING,field.getType());
                assertEquals(name.equals("source")?"Source":"Target",field.getLabel());
                assertEquals(Map.of("minLength",1,"maxLength",cap(form,name),"pattern","[a-z]+","patternHint","Lowercase letters a-z only."),field.getConstraints());
            }
            assertEquals(defaults(form),InputValidator.defaults(spec).asMap());assertEquals(alternate(form),actual.alternateInput());
            assertEquals(InputSpec.DEFAULT_MAX_STEPS,spec.getMaxSteps());assertEquals(InputSpec.DEFAULT_MAX_BYTES,spec.getMaxBytes());
            assertEquals(wire(spec),json.readTree(request(get(ENDPOINT+"/input-spec").param("approach",form),200)));
        }
        assertTrue(assertThrows(InputValidationException.class,()->runner.run(tracer("recursion"),defaults("canonical"))).getFieldErrors().containsKey("source"));
        for(String field:List.of("source","target")) {
            var tooLong=new HashMap<String,Object>(defaults("memoization"));tooLong.put(field,"a".repeat(cap("memoization",field)+1));
            assertTrue(assertThrows(InputValidationException.class,()->runner.run(tracer("memoization"),tooLong)).getFieldErrors().containsKey(field));
        }
        var summaries=json.readTree(request(get("/api/problems"),200));int found=0;
        for(var summary:summaries)if(ID.equals(summary.path("id").asText())) {
            found++;assertEquals(wire(tracer("canonical").inputSpec()),summary.path("inputSpec"));assertEquals("DpTable",summary.path("dsType").asText());
        }
        assertEquals(1,found);
    }

    @Test void exactStandaloneSourcesAndRuntimeAgreeWithIndependentPositionSelections() throws Exception {
        for(String form:FORMS) {
            String display=AnnotatedCode.parse(tracer(form).annotatedCode()).getDisplayCode();assertTrue(display.contains("public class Solution"));
            Path directory=Files.createTempDirectory(temporary,"distinct"),file=directory.resolve("Solution.java");Files.writeString(file,display);
            var errors=new ByteArrayOutputStream();
            assertEquals(0,ToolProvider.getSystemJavaCompiler().run(null,null,errors,"--release","17","-classpath",directory.toString(),"-d",directory.toString(),file.toString()),errors::toString);
            try(var loader=new URLClassLoader(new java.net.URL[]{directory.toUri().toURL()},ClassLoader.getPlatformClassLoader())) {
                var type=loader.loadClass("Solution");var method=type.getMethod("solve",String.class,String.class);
                assertEquals(long.class,method.getReturnType());Object instance=type.getConstructor().newInstance();
                for(var supplied:probes(form)) {
                    long expected=selectionOracle(source(supplied),target(supplied));assertAnswer(form,supplied);
                    assertEquals(expected,((Number)method.invoke(instance,source(supplied),target(supplied))).longValue(),form+supplied);
                }
                for(var supplied:List.of(input("",""),input("","abc"),input("abc","")))
                    assertEquals(selectionOracle(source(supplied),target(supplied)),((Number)method.invoke(instance,source(supplied),target(supplied))).longValue());
                if(!form.equals("recursion")) {
                    // Arithmetic stress outside UI and the official final-answer-fit domain; no API admission claim.
                    assertEquals(2333606220L,((Number)method.invoke(instance,"a".repeat(34),"a".repeat(17))).longValue());
                }
            }
        }
    }

    @Test void independentPositionOracleCountsIndexSetsRatherThanDistinctText() {
        assertEquals(1,selectionOracle("",""));assertEquals(1,selectionOracle("abc",""));assertEquals(0,selectionOracle("","a"));
        assertEquals(4,selectionOracle("ababa","aba"));assertEquals(20,selectionOracle("aaaaaa","aaa"));
        assertEquals(3,selectionOracle("rabbbit","rabbit"));assertEquals(5,selectionOracle("babgbag","bag"));
        assertEquals(0,selectionOracle("abc","abcd"));assertEquals(0,selectionOracle("aaa","b"));
        for(int m=0;m<=12;m++)for(int n=0;n<=10;n++)assertEquals(binomial(m,n),selectionOracle("a".repeat(m),"a".repeat(n)),m+","+n);
    }

    @Test void realCallsHaveSkipFirstMatchChildrenZeroOneBasesAndNullableCaches() {
        for(String form:List.of("recursion","memoization")) {
            var reached=new HashSet<Integer>();
            for(var supplied:List.of(input("aaa","aaa"),input("aaa","bbb"),input("aaaaaa","aaa"),input("aba","aca"),input("a","abc"),input("abc","a")))
                checkCalls(form,supplied).getSteps().forEach(step->reached.add(step.getActiveLine()));
            assertEquals(new HashSet<>(AnnotatedCode.parse(tracer(form).annotatedCode()).getAnchors().values()),reached);
        }
        var reused=checkCalls("memoization",input("aaaaaa","aaa"));
        for(String value:List.of("0","1"))assertTrue(reused.getSteps().stream().anyMatch(step->"cache-hit".equals(step.getVariables().get("event"))&&value.equals(step.getVariables().get("value"))),"Reuses known "+value);
        var sparse=checkCalls("memoization",input("aaa","bbb"));
        var unknown=sparse.getSteps().get(sparse.getStepCount()-1).getDpTable().cells().get(0).get(0);
        assertEquals("·",unknown.value());assertEquals("void",unknown.state());
        assertEquals("0",last(checkCalls("recursion",input("a".repeat(6),"a".repeat(10)))).get("answer"));
    }

    @Test void actualMaximaAndValueHeavyShapesCompleteUnderBothBudgetsAndWireEncodings() throws Exception {
        for(String form:List.of("recursion","memoization")) {
            boolean memo=form.equals("memoization");
            var supplied=input("a".repeat(memo?10:6),"a".repeat(memo?9:6));
            var trace=checkCalls(form,supplied);assertEquals(memo?"109":"127",last(trace).get("calls"));assertEquals(memo?383:446,trace.getStepCount());
            if(memo){assertEquals("65",last(trace).get("computedStates"));assertEquals("44",last(trace).get("cacheHits"));}
            for(var shape:List.of(supplied,input("a".repeat(cap(form,"source")),"a".repeat(memo?5:10)),input("a".repeat(cap(form,"source")),"b".repeat(cap(form,"target"))))) {
                var actual=checkCalls(form,shape);assertTrue(Integer.parseInt(last(actual).get("calls"))<220);
                assertTrue(actual.getSteps().stream().mapToLong(StepEmitter::estimateBytes).sum()<InputSpec.DEFAULT_MAX_BYTES);
                byte[] fullBytes=execute(form,"full",shape),deltaBytes=execute(form,"delta",shape);
                assertTrue(fullBytes.length<InputSpec.DEFAULT_MAX_BYTES,"full bytes="+fullBytes.length);assertTrue(deltaBytes.length<InputSpec.DEFAULT_MAX_BYTES,"delta bytes="+deltaBytes.length);
                var full=json.readTree(fullBytes);var delta=json.readTree(deltaBytes);
                for(var body:List.of(full,delta))assertWire(body,form,shape,actual.getStepCount());assertEquals(full.path("steps"),decode(delta.path("steps"),full.path("steps")));
                if(memo&&target(shape).length()==5&&source(shape).chars().allMatch(c->c=='a'))assertEquals("252",last(actual).get("answer"));
            }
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
                for(var supplied:List.of(defaults(form),alternate(form),input("a".repeat(cap(form,"source")),"b".repeat(cap(form,"target"))))) {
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
            for(String field:List.of("source","target"))for(String bad:List.of("","A","a1","a ","a".repeat(cap(form,field)+1))) {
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
        String a = source(supplied), b = target(supplied);
        var code = AnnotatedCode.parse(tracer(form).annotatedCode());
        var active = new ArrayList<Integer>(); var calls = new HashMap<Integer,Call>();
        var known = new HashMap<String,Long>(); var expectedValues = new HashMap<String,Long>();
        for (int i=0;i<=a.length();i++) for (int j=0;j<=b.length();j++) {
            expectedValues.put(i+","+j, selectionOracle(a.substring(0,i), b.substring(0,j)));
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
                assertTrue(memo); assertEquals(known.get(i+","+j),Long.valueOf(vars.get("value")));
                calls.get(id).hit=true; hits++;
            } else if(Set.of("base","store","combine").contains(event)) {
                long expected=expectedValues.get(i+","+j); assertEquals(String.valueOf(expected),vars.get("value"));
                if(memo)assertNull(known.putIfAbsent(i+","+j,expected),"Each memo state computes once");
                computed.add(i+","+j); evaluations++;
            } else if(event.equals("return")) {
                assertEquals(Integer.valueOf(id),active.remove(active.size()-1));
                assertEquals(String.valueOf(expectedValues.get(i+","+j)),vars.get("value"));
            }
            assertEquals(active.size(),step.getCallStack().size(),event);
            for(int depth=0;depth<active.size();depth++) {
                int callId=active.get(depth);var call=calls.get(callId);
                assertEquals("ways(i="+call.i+",j="+call.j+") #"+callId,step.getCallStack().get(depth));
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
                    var cell=table.cells().get(r).get(c);Long value=known.get(r+","+c);
                    assertEquals(value==null?"·":String.valueOf(value),cell.value());
                    if(value==null)assertEquals("void",cell.state());
                }
            } else assertNull(step.getDpTable());
        }
        assertTrue(active.isEmpty());
        for(var call:calls.values()) {
            var expected=new ArrayList<String>();
            if(!call.hit&&call.i>0&&call.j>0) {
                expected.add((call.i-1)+","+call.j);
                if(a.charAt(call.i-1)==b.charAt(call.j-1))expected.add((call.i-1)+","+(call.j-1));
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
        assertEquals(String.valueOf(selectionOracle(source(supplied),target(supplied))),last(trace).get("answer"));
        assertTrue(trace.getSteps().get(trace.getStepCount()-1).getCallStack().isEmpty());return trace;
    }
    private AlgorithmTracer tracer(String form) { return approaches.resolve(ID,form).tracer(); }
    private static Map<String,String> last(ExecutionTrace trace) { return trace.getSteps().get(trace.getStepCount()-1).getVariables(); }
    private static String source(Map<String,Object> input) { return (String)input.get("source"); }
    private static String target(Map<String,Object> input) { return (String)input.get("target"); }
    private static Map<String,Object> input(String a,String b) { return Map.of("source",a,"target",b); }
    private static int cap(String form,String field) {
        return field.equals("source")?(form.equals("canonical")?12:form.equals("memoization")?10:6)
                :(form.equals("memoization")?9:10);
    }
    private static Map<String,Object> defaults(String form) { return form.equals("recursion")?input("ababa","aba"):input("rabbbit","rabbit"); }
    private static Map<String,Object> alternate(String form) { return form.equals("recursion")?input("aaaaaa","aaa"):input("babgbag","bag"); }

    /** Independent oracle: enumerate source position sets of target size and spell them. */
    private static long selectionOracle(String a,String b) {
        if(b.length()>a.length())return 0;
        if(a.length()>12)throw new IllegalArgumentException("Enumeration covers the complete admitted source domain only");
        long count=0;
        for(int mask=0;mask<(1<<a.length());mask++)if(Integer.bitCount(mask)==b.length()) {
            var spelling=new StringBuilder();for(int i=0;i<a.length();i++)if((mask&(1<<i))!=0)spelling.append(a.charAt(i));
            if(spelling.toString().equals(b))count++;
        }
        return count;
    }
    private static long binomial(int m,int n) {
        if(n>m)return 0;long answer=1;for(int i=1;i<=n;i++)answer=answer*(m-i+1)/i;return answer;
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
        values.addAll(List.of(input("aaaaaa","aaa"),input("abc","xyz"),input("abc","bca"),input("a","abc"),input("abc","a")));
        var random=new Random(120726);int mLimit=cap(form,"source"),nLimit=cap(form,"target");
        for(int sample=0;sample<30;sample++) {
            var a=new StringBuilder();var b=new StringBuilder();int m=1+random.nextInt(mLimit),n=1+random.nextInt(nLimit);
            for(int i=0;i<m;i++)a.append((char)('a'+random.nextInt(4)));for(int j=0;j<n;j++)b.append((char)('a'+random.nextInt(4)));
            values.add(input(a.toString(),b.toString()));
        }
        values.add(input("a".repeat(mLimit),"a".repeat(nLimit)));values.add(input("a".repeat(mLimit),"b".repeat(nLimit)));
        if(!form.equals("recursion"))values.add(input("a".repeat(mLimit),"a".repeat(5)));
        return new ArrayList<>(values);
    }
    private JsonNode wire(Object value) throws Exception { return json.readTree(json.writeValueAsBytes(value)); }
    private byte[] execute(String form,String encoding,Map<String,Object> input) throws Exception {
        return request(post(ENDPOINT+"/execute").param("approach",form).param("encoding",encoding)
                .contentType("application/json").content(json.writeValueAsString(input)),200);
    }
    private byte[] request(MockHttpServletRequestBuilder request,int expectedStatus) throws Exception {
        String client="distinct-approach-"+CLIENTS.incrementAndGet();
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
