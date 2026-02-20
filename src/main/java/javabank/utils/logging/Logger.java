package javabank.utils.logging;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Système de logging simple pour l'application
 * Enregistre les événements dans un fichier et/ou la console
 * 
 * Niveaux de log: DEBUG, INFO, WARN, ERROR
 */
public class Logger {
    
    public enum Level {
        DEBUG(0, "DEBUG"),
        INFO(1, "INFO"),
        WARN(2, "WARN"),
        ERROR(3, "ERROR");
        
        private final int priority;
        private final String name;
        
        Level(int priority, String name) {
            this.priority = priority;
            this.name = name;
        }
        
        public int getPriority() { return priority; }
        public String getName() { return name; }
    }
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = "javabank.log";
    
    private static Logger instance;
    private Level currentLevel = Level.INFO;
    private boolean consoleOutput = true;
    private boolean fileOutput = true;
    private PrintWriter fileWriter;
    
    private Logger() {
        initializeFileWriter();
    }
    
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    /**
     * Initialise le writer pour le fichier de log
     */
    private void initializeFileWriter() {
        try {
            File logDir = new File(LOG_DIR);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            File logFile = new File(logDir, LOG_FILE);
            fileWriter = new PrintWriter(new FileWriter(logFile, true), true);
            
        } catch (IOException e) {
            System.err.println("Impossible d'initialiser le fichier de log: " + e.getMessage());
            fileOutput = false;
        }
    }
    
    /**
     * Configure le niveau de log minimum
     */
    public void setLevel(Level level) {
        this.currentLevel = level;
    }
    
    /**
     * Active/désactive la sortie console
     */
    public void setConsoleOutput(boolean enabled) {
        this.consoleOutput = enabled;
    }
    
    /**
     * Active/désactive la sortie fichier
     */
    public void setFileOutput(boolean enabled) {
        this.fileOutput = enabled;
    }
    
    /**
     * Log un message au niveau DEBUG
     */
    public void debug(String message) {
        log(Level.DEBUG, message, null);
    }
    
    public void debug(String message, Object... args) {
        log(Level.DEBUG, String.format(message, args), null);
    }
    
    /**
     * Log un message au niveau INFO
     */
    public void info(String message) {
        log(Level.INFO, message, null);
    }
    
    public void info(String message, Object... args) {
        log(Level.INFO, String.format(message, args), null);
    }
    
    /**
     * Log un message au niveau WARN
     */
    public void warn(String message) {
        log(Level.WARN, message, null);
    }
    
    public void warn(String message, Throwable throwable) {
        log(Level.WARN, message, throwable);
    }
    
    public void warn(String message, Object... args) {
        log(Level.WARN, String.format(message, args), null);
    }
    
    /**
     * Log un message au niveau ERROR
     */
    public void error(String message) {
        log(Level.ERROR, message, null);
    }
    
    public void error(String message, Throwable throwable) {
        log(Level.ERROR, message, throwable);
    }
    
    public void error(String message, Object... args) {
        log(Level.ERROR, String.format(message, args), null);
    }
    
    /**
     * Méthode principale de logging
     */
    private void log(Level level, String message, Throwable throwable) {
        if (level.getPriority() < currentLevel.getPriority()) {
            return;
        }
        
        String timestamp = DATE_FORMAT.format(new Date());
        String threadName = Thread.currentThread().getName();
        String callerInfo = getCallerInfo();
        
        String formattedMessage = String.format("[%s] [%s] [%s] %s - %s",
            timestamp, level.getName(), threadName, callerInfo, message);
        
        if (consoleOutput) {
            if (level == Level.ERROR) {
                System.err.println(formattedMessage);
            } else {
                System.out.println(formattedMessage);
            }
            
            if (throwable != null) {
                throwable.printStackTrace(level == Level.ERROR ? System.err : System.out);
            }
        }
        
        if (fileOutput && fileWriter != null) {
            fileWriter.println(formattedMessage);
            
            if (throwable != null) {
                throwable.printStackTrace(fileWriter);
            }
            
            fileWriter.flush();
        }
    }
    
    /**
     * Récupère les informations de l'appelant (classe et méthode)
     */
    private String getCallerInfo() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        
        // Trouver le premier élément qui n'est pas dans la classe Logger
        for (int i = 3; i < stackTrace.length; i++) {
            StackTraceElement element = stackTrace[i];
            if (!element.getClassName().equals(this.getClass().getName())) {
                String className = element.getClassName();
                // Simplifier le nom de la classe
                int lastDot = className.lastIndexOf('.');
                if (lastDot > 0) {
                    className = className.substring(lastDot + 1);
                }
                return className + "." + element.getMethodName() + ":" + element.getLineNumber();
            }
        }
        
        return "Unknown";
    }
    
    /**
     * Ferme le logger proprement
     */
    public void close() {
        if (fileWriter != null) {
            fileWriter.close();
        }
    }
    
    /**
     * Log un événement d'audit (toujours enregistré)
     */
    public void audit(String action, Long userId, String details) {
        String message = String.format("AUDIT: action=%s, userId=%d, details=%s", action, userId, details);
        log(Level.INFO, message, null);
    }
    
    /**
     * Log une connexion utilisateur
     */
    public void logLogin(String username, boolean success, String ipAddress) {
        String status = success ? "SUCCESS" : "FAILED";
        String message = String.format("LOGIN %s: user=%s, ip=%s", status, username, ipAddress);
        log(success ? Level.INFO : Level.WARN, message, null);
    }
    
    /**
     * Log une transaction bancaire
     */
    public void logTransaction(String type, Long accountId, double amount, boolean success) {
        String status = success ? "SUCCESS" : "FAILED";
        String message = String.format("TRANSACTION %s: type=%s, accountId=%d, amount=%.2f", 
            status, type, accountId, amount);
        log(Level.INFO, message, null);
    }
}













