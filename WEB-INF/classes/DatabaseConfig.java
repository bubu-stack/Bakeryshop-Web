import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import jakarta.servlet.ServletContext;

public final class DatabaseConfig {
  private static final String CONFIG_PATH = "/WEB-INF/Config.properties";

  private DatabaseConfig() {
  }

  public static Properties load(ServletContext context) throws IOException {
    Properties properties = new Properties();

    try (InputStream input = context.getResourceAsStream(CONFIG_PATH)) {
      if (input == null) {
        throw new IOException(
            "Missing " + CONFIG_PATH
                + ". Copy Config.example.properties to Config.properties "
                + "and enter your local MySQL credentials."
        );
      }
      properties.load(input);
    }

    require(properties, "db.url");
    require(properties, "db.user");
    require(properties, "db.password");
    return properties;
  }

  private static void require(Properties properties, String key) throws IOException {
    String value = properties.getProperty(key);
    if (value == null || value.isBlank()) {
      throw new IOException("Missing required configuration value: " + key);
    }
  }
}
