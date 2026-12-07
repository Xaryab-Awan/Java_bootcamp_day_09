import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class TestRunner {
    public static void runTests(Class<?> clazz) {
        try {
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();

            for (Method method : clazz.getDeclaredMethods()) {
                Test test = method.getAnnotation(Test.class);
                if (test != null && test.enabled()) {
                    System.out.println(test.name());
                    method.setAccessible(true);
                    method.invoke(instance);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
