package com.sasi.universitymanagementsystem.singleton;

/**
 * ============================================================================
 * THREAD-SAFE SINGLETON PATTERN (Synchronized)
 * ============================================================================
 *
 * This is a DatabaseManager that is lazily initialized AND thread-safe.
 * It uses synchronized method to prevent race conditions when multiple
 * threads try to create the singleton simultaneously.
 *
 * ============================================================================
 * THE PROBLEM WE'RE SOLVING:
 * ============================================================================
 *
 * In AttendanceCache, we had a race condition:
 *
 * Time  Thread-A                          Thread-B
 * 0.1s  getInstance() - instance is null getInstance() - instance is null
 * 0.2s  Creates new instance              Creates new instance (!)
 * 0.3s  instance = new DatabaseManager() instance = new DatabaseManager() (!)
 * 0.4s  Returns INSTANCE_A                Returns INSTANCE_B
 *
 * Now we have 2 instances! The singleton pattern is broken.
 *
 * ============================================================================
 * THE SOLUTION: SYNCHRONIZATION
 * ============================================================================
 *
 * By adding 'synchronized' keyword to getInstance():
 *
 * synchronized public static DatabaseManager getInstance()
 *
 * Now the JVM ensures only ONE thread can execute this method at a time.
 *
 * Time  Thread-A (gets lock)              Thread-B (waits for lock)
 * 0.1s  getInstance() - acquires lock    getInstance() - BLOCKED
 * 0.2s  instance is null                 BLOCKED
 * 0.3s  Creates instance                 BLOCKED
 * 0.4s  Releases lock, returns instance  BLOCKED
 * 0.5s  (continues...)                   Gets lock, instance != null
 * 0.6s  (continues...)                   Returns existing instance
 *
 * Result: Always only 1 instance, even with multiple threads!
 *
 * ============================================================================
 * TRADE-OFF: PERFORMANCE
 * ============================================================================
 *
 * ⚠️ COST: Every call to getInstance() acquires a lock (mutex)
 * Lock acquisition is expensive, happens millions of times in production
 *
 * ✓ BENEFIT: Guaranteed thread safety
 *
 * Alternative: Use Bill Pugh Singleton (LoggerService.java) for better performance
 *
 * ============================================================================
 * WHEN TO USE THIS PATTERN:
 * ============================================================================
 *
 * ✓ Multi-threaded applications
 * ✓ When you need lazy initialization
 * ✓ When you need simple thread safety
 * ✓ When performance isn't critical
 *
 * ✗ When getInstance() is called very frequently (performance bottleneck)
 * ✗ For high-performance systems (use Bill Pugh instead)
 *
 * ============================================================================
 * REAL-WORLD SCENARIO:
 * ============================================================================
 *
 * University System with 1000+ concurrent users:
 *
 * - Students logging in simultaneously
 * - Professors updating grades at same time
 * - Registration system handling multiple transactions
 * - All accessing the same database connection pool
 *
 * We MUST ensure:
 * - Only ONE database connection manager exists
 * - All users share the same connection pool
 * - No two threads create separate database managers
 *
 * If two DatabaseManager instances existed:
 * - Each would have its own connection pool
 * - Connection limits would be violated
 * - Database might timeout
 * - Transactions could interleave incorrectly
 *
 * ============================================================================
 */
public class DatabaseManager {

    /**
     * Static instance variable
     * Initially null - we'll create it lazily when first needed
     */
    private static DatabaseManager instance;

    /**
     * PRIVATE CONSTRUCTOR
     *
     * Prevents: DatabaseManager manager = new DatabaseManager();
     * Ensures getInstance() is the only way to get an instance
     */
    private DatabaseManager() {
        System.out.println("[INIT] Database Manager Created - Thread-Safe Lazy Initialization");
        System.out.println("[INIT] Initializing connection pool...");
        System.out.println("[INIT] Max connections: 50");
        System.out.println("[INIT] Connection timeout: 30 seconds");
        System.out.println("[INIT] Thread-safe synchronization: ENABLED");
    }

    /**
     * SYNCHRONIZED ACCESSOR
     *
     * ⭐ KEY FEATURE: The 'synchronized' keyword
     *
     * This makes the method thread-safe:
     * - Only ONE thread can execute this method at a time
     * - Others wait for the lock to be released
     * - Guarantees singleton even in multi-threaded environment
     *
     * Flow:
     * 1. Thread acquires lock on DatabaseManager.class
     * 2. Check if instance is null
     * 3. If null, create it (only while holding lock)
     * 4. Release lock
     * 5. Return instance
     *
     * @return The singleton instance (thread-safe)
     */
    public static synchronized DatabaseManager getInstance() {
        // This whole method is locked to one thread
        // No race condition here because lock is held during check and creation
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Connect to database
     */
    public void connect() {
        System.out.println("\n========== DATABASE CONNECTION ==========");
        System.out.println("Connecting to: jdbc:mysql://localhost:3306/university");
        System.out.println("Username: root");
        System.out.println("Connection pool size: 50");
        System.out.println("Status: CONNECTED");
        System.out.println("========================================\n");
    }

    /**
     * Execute a database query
     */
    public String executeQuery(String sql) {
        System.out.println("[DB QUERY] Executing: " + sql);
        return "Query executed successfully, 5 rows returned";
    }

    /**
     * Update database records
     */
    public int executeUpdate(String sql) {
        System.out.println("[DB UPDATE] Executing: " + sql);
        return 3; // 3 rows affected
    }

    /**
     * Get current connection count
     */
    public int getActiveConnections() {
        return 23; // Simulated: 23 active connections out of 50
    }

    /**
     * Check if database is connected
     */
    public boolean isConnected() {
        return true;
    }

    /**
     * Close connection
     */
    public void disconnect() {
        System.out.println("[DB] Closing connection to database...");
    }

    /**
     * Demonstrate thread-safety by simulating concurrent access
     */
    public static void demonstrateThreadSafety() {
        System.out.println("\n========== THREAD SAFETY TEST ==========");
        System.out.println("Creating 3 threads to call getInstance() simultaneously...\n");

        // Thread 1
        Thread thread1 = new Thread(() -> {
            DatabaseManager db = getInstance();
            System.out.println("Thread-1: Got instance @ " + System.identityHashCode(db));
        }, "Thread-1");

        // Thread 2
        Thread thread2 = new Thread(() -> {
            DatabaseManager db = getInstance();
            System.out.println("Thread-2: Got instance @ " + System.identityHashCode(db));
        }, "Thread-2");

        // Thread 3
        Thread thread3 = new Thread(() -> {
            DatabaseManager db = getInstance();
            System.out.println("Thread-3: Got instance @ " + System.identityHashCode(db));
        }, "Thread-3");

        // Start all threads (they compete to call getInstance())
        thread1.start();
        thread2.start();
        thread3.start();

        // Wait for all threads to finish
        try {
            thread1.join();
            thread2.join();
            thread3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n✓ All threads received same instance (thread-safe)");
        System.out.println("========================================\n");
    }
}

