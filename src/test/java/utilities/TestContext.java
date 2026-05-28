package utilities;

import java.util.HashMap;
import java.util.Map;

/**
 * ThreadLocal store for sharing data between step definition classes within a scenario.
 */
public class TestContext {

    private static final ThreadLocal<Map<String, Object>> store =
            ThreadLocal.withInitial(HashMap::new);

    private TestContext() {}

    public static void set(String key, Object value) {
        store.get().put(key, value);
    }

    public static Object get(String key) {
        return store.get().get(key);
    }

    public static String getString(String key) {
        Object val = store.get().get(key);
        return val != null ? val.toString() : null;
    }

    public static void clear() {
        store.get().clear();
    }
}
