package kz.ku.lms.config;

import java.io.InputStream;
import java.util.Properties;

/**
 * Connection settings for both databases in one place.
 * Values are read from src/main/resources/db.properties (not uploaded to GitHub),
 * so passwords are not stored in the source code.
 */
public class DatabaseConfig {

    private static final Properties props = load();

    // ---------- PostgreSQL (local, port 5432) ----------
    public static final String PG_URL = get("pg.url", "jdbc:postgresql://localhost:5432/lms_forum");
    public static final String PG_USER = get("pg.user", "postgres");
    public static final String PG_PASSWORD = get("pg.password", "");

    // ---------- MongoDB Atlas (cloud) ----------
    public static final String MONGO_URI = get("mongo.uri", "");
    public static final String MONGO_DB = "lms_forum";
    public static final String MONGO_COLLECTION = "forum_posts";

    // Reads db.properties from the resources folder (classpath)
    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                p.load(in);
            } else {
                System.out.println("db.properties not found: copy db.properties.example and fill it in.");
            }
        } catch (Exception e) {
            System.out.println("Cannot read db.properties: " + e.getMessage());
        }
        return p;
    }

    private static String get(String key, String defaultValue) {
        return props.getProperty(key, defaultValue);
    }
}