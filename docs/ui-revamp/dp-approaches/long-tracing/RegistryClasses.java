import com.dsa.ui.DsaApplication;
import com.dsa.ui.approach.*;
import com.dsa.ui.tracer.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import java.nio.file.*;
import java.util.*;
public class RegistryClasses {
 public static void main(String[] args) throws Exception {
  var rows=new ArrayList<Map<String,String>>();
  try(var context=new SpringApplicationBuilder(DsaApplication.class).web(WebApplicationType.NONE).run("--spring.main.banner-mode=off","--logging.level.root=ERROR")) {
   var canonical=context.getBean(TracerRegistry.class);var registry=context.getBean(SolutionApproachRegistry.class);
   for(var tracer:canonical.all())for(var approach:registry.available(tracer.id()))rows.add(Map.of("problemId",tracer.id(),"approachId",approach.id(),"implementationClass",approach.tracer().getClass().getName()));
  }
  Files.write(Path.of(args[0]),new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsBytes(rows));
 }
}
