package TestSupport;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

public final class RetryTransformer implements IAnnotationTransformer {
  @Override
  public void transform(
      ITestAnnotation annotation, Class testClass, Constructor constructor, Method method) {
    if (java.util.Arrays.asList(annotation.getGroups()).contains("retry-safe")) {
      annotation.setRetryAnalyzer(BoundedRetryAnalyzer.class);
    }
  }
}
