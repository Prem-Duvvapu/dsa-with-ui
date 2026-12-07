import com.dsa.ui.DsaApplication;
import com.dsa.ui.approach.*;
import com.dsa.ui.tracer.*;
import com.dsa.ui.tracer.wire.TraceResponse;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/** External verification harness: deliberately has no repository-writing mode. */
public final class ApproachSnapshot {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static JsonNode normalized(JsonNode node) {
        if (node.isObject()) {
            ObjectNode out = JSON.createObjectNode();
            var names = new ArrayList<String>(); node.fieldNames().forEachRemaining(names::add);
            Collections.sort(names); names.forEach(name -> out.set(name, normalized(node.get(name))));
            return out;
        }
        if (node.isArray()) {
            ArrayNode out = JSON.createArrayNode(); node.forEach(value -> out.add(normalized(value))); return out;
        }
        return node;
    }
    private static byte[] bytes(Object value) throws Exception {
        return JSON.writeValueAsBytes(normalized(JSON.valueToTree(value)));
    }
    private static String hash(byte[] value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
    }
    public static void main(String[] arguments) throws Exception {
        if (arguments.length != 1) throw new IllegalArgumentException("Usage: ApproachSnapshot <absolute-external-output-dir>");
        Path out = Path.of(arguments[0]).toAbsolutePath().normalize();
        if (!out.startsWith(Path.of("/home/prem/validation/dsa-distinct-subsequences-dec07")))
            throw new IllegalArgumentException("Output must be in the task external validation directory");
        Files.createDirectories(out);
        if (Files.exists(out.resolve("manifest.json"))) throw new IllegalArgumentException("Refusing to replace an existing manifest");
        var records = new TreeMap<String,Object>();
        int pairs = 0, cases = 0;
        try (var context = new SpringApplicationBuilder(DsaApplication.class).web(WebApplicationType.NONE)
                .run("--spring.main.banner-mode=off", "--logging.level.root=ERROR")) {
            var canonical = context.getBean(TracerRegistry.class);
            var registry = context.getBean(SolutionApproachRegistry.class);
            var runner = context.getBean(TraceRunner.class);
            for (var owner : canonical.all()) {
                var available = new ArrayList<>(registry.available(owner.id()));
                available.sort(Comparator.comparing(SolutionApproach::id));
                if (available.isEmpty()) throw new IllegalStateException("No approaches for " + owner.id());
                for (var approach : available) {
                    pairs++;
                    for (String sample : List.of("default", "alternate")) {
                        var trace = sample.equals("default") ? runner.runDefaults(approach.tracer())
                                : runner.run(approach.tracer(), approach.tracer().alternateInput());
                        cases++;
                        for (String encoding : List.of("full", "delta")) {
                            String key = owner.id()+"__"+approach.id()+"__"+sample+"__"+encoding;
                            var payload = new LinkedHashMap<String,Object>();
                            payload.put("summary", approach.summaryView());
                            payload.put("annotatedSource", approach.tracer().annotatedCode());
                            payload.put("response", TraceResponse.of(trace, encoding, approach));
                            byte[] value = bytes(payload);
                            try (var stream = new GZIPOutputStream(Files.newOutputStream(out.resolve(key+".json.gz")))) { stream.write(value); }
                            records.put(key, Map.of("sha256",hash(value),"normalizedBytes",value.length,
                                    "steps",trace.getStepCount(),"truncated",trace.isTruncated()));
                        }
                    }
                }
            }
            var manifest = Map.of("canonicalOwners",canonical.size(),"availableApproaches",pairs,
                    "executions",cases,"encodingsPerExecution",2,"records",records);
            Files.write(out.resolve("manifest.json"), bytes(manifest));
            System.out.println("SNAPSHOT PASS owners="+canonical.size()+" approaches="+pairs+" executions="+cases+" payloads="+records.size());
        }
    }
}
