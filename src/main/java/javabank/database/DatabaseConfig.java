package javabank.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration de la base de données
 * Charge les paramètres depuis un fichier de configuration externe
 * pour une meilleure sécurité (ne pas hardcoder les identifiants)
 */
public class DatabaseConfig {
    
    private static DatabaseConfig instance;
    private Properties properties;
    
    // Valeurs par défaut (pour développement)
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/javabank";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    private DatabaseConfig() {
        properties = new Properties();
        loadProperties();
    }
    
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }
    
    private void loadProperties() {
        try {
            // Essayer de charger depuis le fichier de configuration
            InputStream input = new FileInputStream("config/database.properties");
            properties.load(input);
            input.close();
            System.out.println("[DatabaseConfig] Configuration chargée depuis config/database.properties");
        } catch (IOException e) {
            // Utiliser les valeurs par défaut
            System.out.println("[DatabaseConfig] Fichier de configuration non trouvé, utilisation des valeurs par défaut");
            properties.setProperty("db.url", DEFAULT_URL);
            properties.setProperty("db.user", DEFAULT_USER);
            properties.setProperty("db.password", DEFAULT_PASSWORD);
            properties.setProperty("db.driver", DEFAULT_DRIVER);
        }
    }
    
    public String getUrl() {
        return properties.getProperty("db.url", DEFAULT_URL);
    }
    
    public String getUser() {
        return properties.getProperty("db.user", DEFAULT_USER);
    }
    
    public String getPassword() {
        return properties.getProperty("db.password", DEFAULT_PASSWORD);
    }
    
    public String getDriver() {
        return properties.getProperty("db.driver", DEFAULT_DRIVER);
    }
    
    // Pool de connexions
    public int getMaxPoolSize() {
        return Integer.parseInt(properties.getProperty("db.pool.maxSize", "10"));
    }
    
    public int getMinPoolSize() {
        return Integer.parseInt(properties.getProperty("db.pool.minSize", "2"));
    }
}













