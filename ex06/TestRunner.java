import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class TestRunner {
    public static void runTests(Class<?> clazz) {
        try {
            Constructor<?> constructor = clazz.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();

            Method before = null;
            Method after = null;
            Method beforeClass = null;
            Method afterClass = null;
            List<Method> tests = new ArrayList<>();

            for (Method method : clazz.getDeclaredMethods()) {
                method.setAccessible(true);
                if (method.isAnnotationPresent(Before.class)) {
                    before = method;
                }
                if (method.isAnnotationPresent(After.class)) {
                    after = method;
                }
                if (method.isAnnotationPresent(BeforeClass.class)) {
                    beforeClass = method;
                }
                if (method.isAnnotationPresent(AfterClass.class)) {
                    afterClass = method;
                }
                Test test = method.getAnnotation(Test.class);
                if (test != null && test.enabled()) {
                    tests.add(method);
                }
            }

            invoke(beforeClass, instance);
            for (Method test : tests) {
                System.out.println(test.getAnnotation(Test.class).name());
                invoke(before, instance);
                invoke(test, instance);
                invoke(after, instance);
            }
            invoke(afterClass, instance);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static void invoke(Method method, Object instance)
            throws IllegalAccessException, InvocationTargetException {
        if (method != null) {
            method.invoke(instance);
        }
    }
}
