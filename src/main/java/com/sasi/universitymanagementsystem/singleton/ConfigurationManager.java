package com.sasi.universitymanagementsystem.singleton;

/**
 * ============================================================================
 * EAGER INITIALIZATION SINGLETON PATTERN
 * ============================================================================
 *
 * This is a ConfigurationManager that loads application settings immediately
 * when the JVM starts. It uses Eager Initialization, meaning the singleton
 * instance is created as soon as the class is loaded into memory.
 *
 * ============================================================================
 * HOW IT WORKS:
 * ============================================================================
 *
 * 1. STATIC INITIALIZATION:
 *    - The static field 'INSTANCE' is initialized when the class loads
 *    - The constructor is called immediately (not delayed)
 *    - This happens only once in the entire application lifecycle
 *
 * 2. PRIVATE CONSTRUCTOR:
 *    - Prevents external code from using 'new ConfigurationManager()'
 *    - Ensures no other instances can be created
 *    - If someone tries to instantiate: "ConfigurationManager c = new ConfigurationManager()"
 *      they get a compile error because it's private
 *
 * 3. STATIC ACCESSOR METHOD:
 *    - Just returns the pre-created INSTANCE
 *    - No null checking needed because instance is guaranteed to exist
 *    - Very fast (just a reference return, no creation logic)
 *
 * ============================================================================
 * WHEN TO USE EAGER INITIALIZATION:
 * ============================================================================
 *
 * ✓ Configuration data needed at startup
 * ✓ Heavy initialization that doesn't hurt to do immediately
 * ✓ Resources that MUST exist from the beginning
 * ✓ When you want guaranteed initialization timing
 *
 * ✗ If the singleton might never be used (wastes memory)
 * ✗ If initialization takes a long time
 * ✗ If initialization might fail at startup
 *
 * ============================================================================
 * REAL-WORLD SCENARIO:
 * ============================================================================
 *
 * When the University System starts, we immediately need:
 * - Database URL
 * - Max concurrent users
 * - Log file location
 * - Security tokens
 *
 * We CAN'T proceed without this information, so eager loading makes sense.
 * If configuration fails to load, the whole application fails at startup,
 * which is actually GOOD - better to fail fast than run with bad config.
 *
 * ============================================================================
 */
public class ConfigurationManager {

    // The single instance created eagerly when class is loaded
    // This initialization happens ONCE when ConfigurationManager.class is loaded
    // Whether or not we ever call getInstance()
    private static final ConfigurationManager INSTANCE = new ConfigurationManager();

    /**
     * PRIVATE CONSTRUCTOR
     *
     * This is the KEY to the Singleton pattern.
     * By making it private, we prevent anyone from doing:
     *     ConfigurationManager manager = new ConfigurationManager();
     *
     * This ensures there's only ONE way to get an instance: via getInstance()
     */
    private ConfigurationManager() {
        // Initialization happens here, immediately when class loads
        System.out.println("[INIT] Configuration Manager Loaded - Eager Initialization");
        System.out.println("[INIT] Database URL: jdbc:mysql://localhost:3306/university");
        System.out.println("[INIT] Max Concurrent Users: 1000");
        System.out.println("[INIT] Log Location: /var/logs/university");
    }

    /**
     * PUBLIC ACCESSOR
     *
     * This is the ONLY way to get the singleton instance.
     * It returns the pre-created instance without any creation logic.
     *
     * @return The singleton instance (same instance every time)
     */
    public static ConfigurationManager getInstance() {
        return INSTANCE;
    }

    /**
     * Display current configuration settings
     */
    public void showConfig() {
        System.out.println("\n========== CONFIGURATION SETTINGS ==========");
        System.out.println("System: University Management System");
        System.out.println("Version: 1.0.0");
        System.out.println("Database: MySQL");
        System.out.println("Max Users: 1000");
        System.out.println("Cache Enabled: true");
        System.out.println("Security Level: High");
        System.out.println("==========================================\n");
    }

    /**
     * Get a specific configuration value
     */
    public String getConfigValue(String key) {
        switch (key) {
            case "db.url":
                return "jdbc:mysql://localhost:3306/university";
            case "db.driver":
                return "com.mysql.cj.jdbc.Driver";
            case "max.users":
                return "1000";
            case "log.location":
                return "/var/logs/university";
            case "security.token":
                return "SECRET_TOKEN_XYZ";
            default:
                return "Configuration key not found: " + key;
        }
    }
}


