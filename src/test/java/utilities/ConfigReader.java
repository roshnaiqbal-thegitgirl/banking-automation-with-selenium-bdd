package utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties config = new Properties();
    private static final Properties testData = new Properties();

    static {
        load("config.properties", config);
        load("testdata.properties", testData);
    }

    private static void load(String fileName, Properties target) {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) throw new RuntimeException(fileName + " not found on classpath");
            target.load(in);
            log.info("{} loaded successfully", fileName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + fileName, e);
        }
    }

    public static String get(String key) {
        String value = config.getProperty(key);
        if (value == null) value = testData.getProperty(key);
        if (value == null) log.warn("Property '{}' not found in any properties file", key);
        return value;
    }

    public static String getTestData(String key) {
        String value = testData.getProperty(key);
        if (value == null) log.warn("Test data key '{}' not found", key);
        return value;
    }
}
