import java.nio.file.*;
import java.util.*;
import java.net.*;
import javax.tools.ToolProvider;
public class RunCoreTests {
    public static void main(String[] args) throws Exception {
        Path root=Path.of("").toAbsolutePath(), output=Files.createTempDirectory("fr01-core-");
        try {
            List<String> argsList=new ArrayList<>(List.of("-source","21","-target","21","-d",output.toString()));
            try(var paths=Files.walk(root.resolve("src/main/java"))) {
                paths.filter(p->p.toString().endsWith(".java")&&!p.toString().contains(java.io.File.separator+"web"+java.io.File.separator)).forEach(p->argsList.add(p.toString()));
            }
            argsList.add(root.resolve("src/test/java/portfolio/fr01/CoreSelfTest.java").toString());
            var compiler=ToolProvider.getSystemJavaCompiler();
            if(compiler==null || compiler.run(null,System.out,System.err,argsList.toArray(String[]::new))!=0) throw new IllegalStateException("Core compilation failed");
            try(var loader=new URLClassLoader(new URL[]{output.toUri().toURL()},ClassLoader.getPlatformClassLoader())){
                loader.loadClass("portfolio.fr01.CoreSelfTest").getMethod("main",String[].class).invoke(null,(Object)new String[0]);
            }
        } finally {
            try(var paths=Files.walk(output)){ for(var path:paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path); }
        }
    }
}
