package config;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class JPAUtil {

    private static final String PERSISTENCE_UNIT_NAME = "myJournalPU";
    private static EntityManagerFactory factory;
    private static Path overrideDbPath;

    public static void setDatabasePath(Path dbPath) {
        if (factory != null) {
            closeEntityManagerFactory();
        }
        overrideDbPath = dbPath;
    }

    public static Path getDatabasePath() {
        return overrideDbPath;
    }

    public static EntityManager getEntityManager() {
        if (factory == null) {
            Map<String, String> properties = null;
            try {
                properties = loadExternalProperties();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME, properties);

        }
        return factory.createEntityManager();
    }

    private static String getApplicationPath() {
        try {
            String path = JPAUtil.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            return new File(path).getParent();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private static Map<String, String> loadExternalProperties() throws IOException {
        boolean found = false;
        Properties props = new Properties();
        File propertiesFile = new File(getApplicationPath(),"database.properties");

        if (propertiesFile.exists()) {
            try (FileInputStream fis = new FileInputStream(propertiesFile)) {
                props.load(fis);
                found=true;
                System.out.println("Loaded properties from " + propertiesFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("Failed to load database.properties: " + e.getMessage());
            }
        } else {
            System.err.println("database.properties file not found at: " + propertiesFile.getAbsolutePath());
        }


        if (!found) {
            try (InputStream is = JPAUtil.class.getResourceAsStream("/config/devdatabase.properties")) {
                if (is != null) {
                    props.load(is);
                    found = true;
                    System.out.println("Loaded properties from classpath.");
                } else if (overrideDbPath == null) {
                    throw new IOException("devdatabase.properties file not found in the classpath!");
                }
            }
        }
        if (!found && overrideDbPath != null) {
            props.setProperty("javax.persistence.jdbc.user", "");
            props.setProperty("javax.persistence.jdbc.password", "");
            props.setProperty("javax.persistence.jdbc.driver", "org.sqlite.JDBC");
            props.setProperty("hibernate.dialect", "org.sqlite.hibernate.dialect.SQLiteDialect");
            props.setProperty("hibernate.hbm2ddl.auto", "none");
            found = true;
        }
        if (!found) {
            String message = "jpa.properties file not found!";
            System.err.println(message);
            throw new RuntimeException(message);
        }


        Map<String, String> properties = new HashMap<>();
        for (String key : props.stringPropertyNames()) {
            properties.put(key, props.getProperty(key));
        }
        if (overrideDbPath != null) {
            properties.put("javax.persistence.jdbc.url",
                    "jdbc:sqlite:" + overrideDbPath.toAbsolutePath().toString() + "?date_class=TEXT&date_string_format=yyyy-MM-dd");
        }

        return properties;
    }

    public static void closeEntityManagerFactory() {
        if (factory != null) {
            factory.close();
            factory = null;
        }
    }
}



