package TestSupport;

import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.testng.*;

/** full-testng.xml and its included suites are the one authoritative UI scope. */
public final class AuthorizedScope implements IMethodInterceptor {
  private static final Set<String> CLASSES = load("full-testng.xml", new HashSet<>());

  public static Set<String> classes() {
    return CLASSES;
  }

  private static Set<String> load(String resource, Set<String> visited) {
    if (!visited.add(resource))
      throw new IllegalStateException("Repeated/cyclic suite: " + resource);
    try (var input = AuthorizedScope.class.getResourceAsStream("/" + resource)) {
      if (input == null) throw new IllegalStateException("Missing scope suite: " + resource);
      var factory = DocumentBuilderFactory.newInstance();
      factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
      factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
      factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
      var document = factory.newDocumentBuilder().parse(input);
      Set<String> result = new HashSet<>();
      var classes = document.getElementsByTagName("class");
      for (int i = 0; i < classes.getLength(); i++)
        result.add(classes.item(i).getAttributes().getNamedItem("name").getNodeValue());
      var includes = document.getElementsByTagName("suite-file");
      for (int i = 0; i < includes.getLength(); i++) {
        String path = includes.item(i).getAttributes().getNamedItem("path").getNodeValue();
        if (!path.matches("[a-z-]+\\.xml"))
          throw new IllegalStateException("Invalid suite include: " + path);
        result.addAll(load(path, visited));
      }
      return Set.copyOf(result);
    } catch (Exception failure) {
      throw new IllegalStateException("Cannot load authorized scope", failure);
    }
  }

  @Override
  public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
    for (var invocation : methods) {
      var method = invocation.getMethod();
      if (Arrays.asList(method.getGroups()).contains("ui")
          && !CLASSES.contains(method.getTestClass().getName()))
        throw new IllegalArgumentException(
            "UI test outside authorized scope: " + method.getTestClass().getName());
    }
    return methods;
  }
}
