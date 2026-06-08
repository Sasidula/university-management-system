package com.sasi.universitymanagementsystem.demo;

import com.sasi.universitymanagementsystem.singleton.ConfigurationManager;
import com.sasi.universitymanagementsystem.singleton.AttendanceCache;
import com.sasi.universitymanagementsystem.singleton.DatabaseManager;
import com.sasi.universitymanagementsystem.singleton.LoggerService;
import com.sasi.universitymanagementsystem.singleton.SecurityManager;
// Note: Not using wildcard import due to java.lang.SecurityManager conflict

/**
 * ============================================================================
 * UNIVERSITY MANAGEMENT SYSTEM - SINGLETON PATTERN DEMO
 * ============================================================================
 *
 * This is the main presentation demo that showcases all 5 Singleton implementations
 * working together in a realistic University Management System scenario.
 *
 * ============================================================================
 * PRESENTATION NARRATIVE (for the presenter):
 * ============================================================================
 *
 * "Imagine a University Management System with thousands of concurrent users.
 *  Instead of creating new service objects repeatedly, we use Singleton to
 *  maintain shared resources.
 *
 *  Let me walk you through 5 different Singleton implementations, each optimized
 *  for different scenarios in our university system.
 *
 *  First, Configuration Manager loads eagerly...
 *  Then Attendance Cache loads lazily...
 *  The Database Manager is thread-safe...
 *  Logger uses Bill Pugh for performance...
 *  And Security Manager uses Enum for ultimate protection."
 *
 * ============================================================================
 * SYSTEM ARCHITECTURE:
 * ============================================================================
 *
 * University Management System
 * │
 * ├── Configuration Manager (Eager Initialization)
 * │   └─ Loads immediately at startup
 * │   └─ All config values ready
 * │   └─ No null-checking needed
 * │
 * ├── Attendance Cache (Lazy Initialization)
 * │   └─ Created only when first accessed
 * │   └─ Saves memory if never used
 * │   └─ Simple to understand
 * │
 * ├── Database Manager (Thread-Safe Synchronized)
 * │   └─ Handles multiple concurrent users
 * │   └─ Protected connection pool
 * │   └─ Synchronized getInstance() method
 * │
 * ├── Logger Service (Bill Pugh - Best Practice)
 * │   └─ High performance (no sync overhead)
 * │   └─ Thread-safe (ClassLoader magic)
 * │   └─ Used millions of times per day
 * │
 * └── Security Manager (Enum - Most Secure)
 *     └─ Protected against reflection attacks
 *     └─ Protected against serialization attacks
 *     └─ Clearest and simplest syntax
 *
 * ============================================================================
 */
public class SingletonDemo {

    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║         UNIVERSITY MANAGEMENT SYSTEM - SINGLETON DEMO              ║");
        System.out.println("║              Demonstrating 5 Singleton Patterns                    ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝\n");

        // Demo each singleton pattern
        demoEagerInitialization();
        demoLazyInitialization();
        demoThreadSafeSingleton();
        demoBillPughSingleton();
        demoEnumSingleton();

        // Advanced demonstrations
        demonstrateAdvancedConcepts();

        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                      DEMO COMPLETED SUCCESSFULLY                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝\n");
    }

    // ========================================================================
    // DEMO 1: EAGER INITIALIZATION SINGLETON
    // ========================================================================

    /**
     * Demonstrates Eager Initialization Singleton Pattern
     *
     * CONCEPT:
     * - Instance created immediately when class loads
     * - No delay, configuration ready right away
     * - Perfect for system startup requirements
     *
     * SCENARIO:
     * When the university system boots up, it MUST load configuration immediately.
     * Database URL, connection limits, log locations - all needed before anything else runs.
     *
     * PRESENTER TALK:
     * "First, we have the Configuration Manager using Eager Initialization.
     *  When the application starts, it loads all configuration settings immediately.
     *  See the log message - it printed right away, even before we called getInstance().
     *  This is because the instance was created when the class loaded."
     */
    private static void demoEagerInitialization() {
        System.out.println("\n┌─ DEMO 1: EAGER INITIALIZATION SINGLETON ─────────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern: Eager Initialization                                    │");
        System.out.println("│ When Instance is Created: When class loads (immediate)           │");
        System.out.println("│ Thread Safety: Yes (no concurrency issues)                       │");
        System.out.println("│ Use Case: Configuration, system startup requirements             │");
        System.out.println("│                                                                   │");

        // Notice: We haven't called getInstance() yet, but the constructor already ran!
        // Look at the console output above - "[INIT] Configuration Loaded" appeared
        ConfigurationManager config = ConfigurationManager.getInstance();
        config.showConfig();

        // Demonstrate that only one instance exists
        ConfigurationManager config2 = ConfigurationManager.getInstance();
        System.out.println("Instance 1: " + System.identityHashCode(config));
        System.out.println("Instance 2: " + System.identityHashCode(config2));
        System.out.println("Same instance? " + (config == config2) + " ✓\n");

        System.out.println("└───────────────────────────────────────────────────────────────────┘");
    }

    // ========================================================================
    // DEMO 2: LAZY INITIALIZATION SINGLETON
    // ========================================================================

    /**
     * Demonstrates Lazy Initialization Singleton Pattern
     *
     * CONCEPT:
     * - Instance created only when first requested
     * - Saves memory if never used
     * - Simple implementation (basic if statement)
     *
     * WARNING:
     * - NOT thread-safe (see synchronized version: DatabaseManager)
     *
     * SCENARIO:
     * Attendance data is huge (years of records), but not always needed immediately.
     * A system might run for minutes without checking attendance.
     * Why load it if nobody needs it?
     *
     * PRESENTER TALK:
     * "Next, we have Attendance Cache using Lazy Initialization.
     *  Notice: No log message appeared during class loading.
     *  The instance is created ONLY when we first call getInstance().
     *  This saves memory - if attendance is never checked, we never create this object.
     *  However, this basic version isn't thread-safe.
     *  In multi-threaded scenarios, we use synchronization (like DatabaseManager)."
     */
    private static void demoLazyInitialization() {
        System.out.println("\n┌─ DEMO 2: LAZY INITIALIZATION SINGLETON ──────────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern: Lazy Initialization                                     │");
        System.out.println("│ When Instance is Created: On first getInstance() call            │");
        System.out.println("│ Thread Safety: NO (not thread-safe by default)                   │");
        System.out.println("│ Use Case: Heavy resources that might not be used                 │");
        System.out.println("│                                                                   │");

        // First call - instance created
        System.out.println("First getInstance() call:");
        AttendanceCache attendance1 = AttendanceCache.getInstance();
        attendance1.loadAttendance();

        // Second call - same instance returned
        System.out.println("\nSecond getInstance() call (same instance returned):");
        AttendanceCache attendance2 = AttendanceCache.getInstance();
        System.out.println("Instance 1: " + System.identityHashCode(attendance1));
        System.out.println("Instance 2: " + System.identityHashCode(attendance2));
        System.out.println("Same instance? " + (attendance1 == attendance2) + " ✓");

        // Mark student attendance
        attendance1.markAttendance("STU001", "JAVA101", true);

        System.out.println("\n└───────────────────────────────────────────────────────────────────┘");
    }

    // ========================================================================
    // DEMO 3: THREAD SAFE SINGLETON (SYNCHRONIZED)
    // ========================================================================

    /**
     * Demonstrates Thread-Safe Synchronized Singleton Pattern
     *
     * CONCEPT:
     * - Lazy initialization + thread-safe synchronization
     * - Only one thread can execute getInstance() at a time
     * - Guarantees only one instance even with concurrent access
     *
     * TRADE-OFF:
     * - Performance penalty: every getInstance() call acquires a lock
     * - In high-frequency operations, this becomes a bottleneck
     *
     * SCENARIO:
     * The university has 1000+ concurrent students logging in.
     * All of them need the database connection pool.
     * We MUST ensure only one DatabaseManager exists, even with simultaneous access.
     *
     * PRESENTER TALK:
     * "Now we have DatabaseManager using Thread-Safe Singleton.
     *  This uses the 'synchronized' keyword on getInstance().
     *  This ensures that even if 1000 students try to login simultaneously,
     *  they all get the same database manager instance.
     *  The synchronized keyword prevents multiple instances from being created.
     *  However, synchronization has performance costs - see next pattern for better solution."
     */
    private static void demoThreadSafeSingleton() {
        System.out.println("\n┌─ DEMO 3: THREAD SAFE SINGLETON (SYNCHRONIZED) ────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern: Thread-Safe Lazy Initialization                         │");
        System.out.println("│ When Instance is Created: On first getInstance() call            │");
        System.out.println("│ Thread Safety: YES (synchronized method)                         │");
        System.out.println("│ Use Case: Multi-threaded apps, lazy loading needed               │");
        System.out.println("│ Trade-off: Lock overhead on every getInstance() call             │");
        System.out.println("│                                                                   │");

        DatabaseManager db = DatabaseManager.getInstance();
        db.connect();

        db.executeQuery("SELECT * FROM students WHERE enrollment_status = 'ACTIVE'");
        System.out.println("Active connections: " + db.getActiveConnections() + "/50");

        // Demonstrate thread safety with multiple threads
        DatabaseManager.demonstrateThreadSafety();

        System.out.println("└───────────────────────────────────────────────────────────────────┘");
    }

    // ========================================================================
    // DEMO 4: BILL PUGH SINGLETON (BEST PRACTICE)
    // ========================================================================

    /**
     * Demonstrates Bill Pugh Singleton Pattern
     *
     * CONCEPT:
     * - Combines best of all approaches
     * - Lazy initialization (instance created on first use)
     * - Thread-safe (ClassLoader ensures atomic initialization)
     * - High performance (no synchronization overhead)
     *
     * HOW:
     * - Uses nested static helper class (Holder)
     * - Holder.INSTANCE accessed on first getInstance() call
     * - ClassLoader loads Holder atomically (thread-safe)
     * - Subsequent calls just read static field (very fast!)
     *
     * PERFORMANCE:
     * - ~5-10 nanoseconds per call (vs 100+ ns with synchronized)
     * - No lock/mutex overhead
     * - Perfect for high-frequency operations
     *
     * SCENARIO:
     * Logger is used thousands of times per day. Every action logs something.
     * With synchronized getInstance(), logging would be a bottleneck.
     * Bill Pugh gives us thread safety WITHOUT the lock overhead.
     *
     * PRESENTER TALK:
     * "This is Logger Service using Bill Pugh - the BEST PRACTICE for Singleton.
     *  It uses a nested helper class (Holder) that contains the static instance.
     *  When getInstance() is called, it accesses Holder.INSTANCE.
     *  This triggers the ClassLoader to initialize Holder, creating the instance.
     *  Java's ClassLoader is thread-safe, so this is guaranteed to create only one instance.
     *  AND there's no synchronized keyword, so getInstance() is blazingly fast!
     *  This is what Google, Netflix, and professional systems use.
     *  It's called 'Bill Pugh' because Bill Pugh proposed this pattern."
     */
    private static void demoBillPughSingleton() {
        System.out.println("\n┌─ DEMO 4: BILL PUGH SINGLETON (BEST PRACTICE) ─────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern: Bill Pugh (Nested Helper Class)                         │");
        System.out.println("│ When Instance is Created: On first getInstance() call            │");
        System.out.println("│ Thread Safety: YES (ClassLoader guarantees atomicity)            │");
        System.out.println("│ Performance: EXCELLENT (no lock overhead)                        │");
        System.out.println("│ Use Case: High-frequency operations (logging, caching)           │");
        System.out.println("│                                                                   │");

        LoggerService logger = LoggerService.getInstance();
        logger.log("System startup complete");
        logger.log("Database connected successfully");
        logger.log("Configuration loaded");
        logger.log("Security manager initialized");
        logger.log("All systems operational");

        // Performance demonstration
        LoggerService.demonstratePerformance();

        // Thread safety demonstration
        LoggerService.demonstrateThreadSafety();

        System.out.println("└───────────────────────────────────────────────────────────────────┘");
    }

    // ========================================================================
    // DEMO 5: ENUM SINGLETON (MOST SECURE)
    // ========================================================================

    /**
     * Demonstrates Enum Singleton Pattern
     *
     * CONCEPT:
     * - Simplest and most secure implementation
     * - Protected against reflection attacks
     * - Protected against serialization attacks
     * - Protected against cloning attacks
     * - All security at JVM level
     *
     * SYNTAX:
     * Much simpler than other patterns:
     *     public enum SecurityManager { INSTANCE; }
     * vs
     *     public class SecurityManager {
     *         private static SecurityManager instance;
     *         public static synchronized SecurityManager getInstance() { ... }
     *         private SecurityManager() { }
     *     }
     *
     * PROTECTION:
     * - Cannot create via reflection (JVM forbids it)
     * - Cannot create via serialization (JVM special-cases enums)
     * - Cannot clone (throws exception)
     *
     * SCENARIO:
     * Security Manager handles authentication and authorization.
     * Hackers might try reflection attacks to bypass security.
     * Enum Singleton is the ultimate defense against such attacks.
     *
     * PRESENTER TALK:
     * "Finally, we have the Security Manager using Enum Singleton.
     *  This is the MOST SECURE implementation.
     *  It's protected against reflection attacks, serialization attacks, and cloning attacks.
     *  The code is incredibly simple - just an enum with an INSTANCE constant.
     *  The JVM provides the protection at a fundamental level.
     *  If a hacker tries to use reflection to create a fake security manager,
     *  the JVM will throw an exception before they can do any damage.
     *  This is the pattern used in enterprise security frameworks like Spring Security."
     */
    private static void demoEnumSingleton() {
        System.out.println("\n┌─ DEMO 5: ENUM SINGLETON (MOST SECURE) ───────────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern: Enum Singleton                                          │");
        System.out.println("│ When Instance is Created: When class loads (eager)               │");
        System.out.println("│ Thread Safety: YES (guaranteed by enum implementation)           │");
        System.out.println("│ Security: MAXIMUM (protected at JVM level)                       │");
        System.out.println("│ Use Case: Security-sensitive components                          │");
        System.out.println("│                                                                   │");

        // Direct access to enum constant (simpler than getInstance())
        SecurityManager.INSTANCE.authenticate("admin");

        // Check authorization
        SecurityManager.INSTANCE.authorize("student", "VIEW_GRADES");
        SecurityManager.INSTANCE.authorize("professor", "DELETE_USER");

        // Demonstrate security protections
        SecurityManager.demonstrateEnumSecurity();
        SecurityManager.demonstrateEnumSingleton();

        System.out.println("└───────────────────────────────────────────────────────────────────┘");
    }

    // ========================================================================
    // ADVANCED DEMONSTRATIONS
    // ========================================================================

    /**
     * Demonstrates advanced concepts and integration
     */
    private static void demonstrateAdvancedConcepts() {
        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    ADVANCED CONCEPTS                              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝\n");

        demonstrateFullSystemWorkflow();
        demonstrateComparisonTable();
    }

    /**
     * Demonstrates a full university system workflow using all singletons
     */
    private static void demonstrateFullSystemWorkflow() {
        System.out.println("┌─ WORKFLOW: Student Registration ──────────────────────────────────┐");
        System.out.println("│                                                                   │");

        System.out.println("\nStep 1: System Startup - Load Configuration");
        ConfigurationManager config = ConfigurationManager.getInstance();
        System.out.println("✓ Database URL: " + config.getConfigValue("db.url"));

        System.out.println("\nStep 2: Establish Database Connection");
        DatabaseManager db = DatabaseManager.getInstance();
        db.connect();

        System.out.println("\nStep 3: Authenticate User");
        SecurityManager.INSTANCE.authenticate("student@university.edu");

        System.out.println("\nStep 4: Log Action");
        LoggerService logger = LoggerService.getInstance();
        logger.log("Student registered: STU001");

        System.out.println("\nStep 5: Load Attendance Records (Lazy)");
        AttendanceCache attendance = AttendanceCache.getInstance();
        attendance.loadAttendance();

        System.out.println("\nStep 6: Mark Student Attendance");
        attendance.markAttendance("STU001", "JAVA101", true);
        logger.log("Attendance marked for STU001");

        System.out.println("\n│                                                                   │");
        System.out.println("└───────────────────────────────────────────────────────────────────┘\n");
    }

    /**
     * Prints a comparison table of all singleton patterns
     */
    private static void demonstrateComparisonTable() {
        System.out.println("┌─ COMPARISON TABLE ────────────────────────────────────────────────┐");
        System.out.println("│                                                                   │");
        System.out.println("│ Pattern              │ Lazy  │ Thread │ Perf │ Secure │ Use       │");
        System.out.println("│ ─────────────────────┼───────┼────────┼──────┼────────┼──────────│");
        System.out.println("│ Eager                │  No   │  Yes   │ Avg  │ Medium │ Config   │");
        System.out.println("│ Lazy Basic           │  Yes  │  No    │ Good │ Medium │ Demo     │");
        System.out.println("│ Synchronized         │  Yes  │  Yes   │ Poor │ Medium │ Safe+Lz  │");
        System.out.println("│ Bill Pugh (BEST)     │  Yes  │  Yes   │Great │ High   │ Logging  │");
        System.out.println("│ Enum (SECURE)        │  No   │  Yes   │ Avg  │Extreme │Security  │");
        System.out.println("│ ─────────────────────┼───────┼────────┼──────┼────────┼──────────│");
        System.out.println("│                                                                   │");
        System.out.println("│ Legend:                                                           │");
        System.out.println("│   Lazy: Instance created on first use (not at class load)         │");
        System.out.println("│   Thread: Thread-safe for concurrent access                      │");
        System.out.println("│   Perf: Performance of getInstance() calls                       │");
        System.out.println("│   Secure: Protection against reflection/serialization attacks    │");
        System.out.println("│                                                                   │");
        System.out.println("└───────────────────────────────────────────────────────────────────┘\n");
    }

    // ========================================================================
    // HELPER METHOD: Print section header
    // ========================================================================

    private static void printSection(String title) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("  " + title);
        System.out.println("=".repeat(70));
    }
}


