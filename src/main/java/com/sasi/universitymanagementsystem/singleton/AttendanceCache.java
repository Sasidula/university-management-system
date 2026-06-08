package com.sasi.universitymanagementsystem.singleton;

/**
 * ============================================================================
 * LAZY INITIALIZATION SINGLETON PATTERN
 * ============================================================================
 *
 * This is an AttendanceCache that is created ONLY when someone first requests it.
 * It uses Lazy Initialization, meaning the singleton instance is created on
 * first use, not when the class loads.
 *
 * ============================================================================
 * HOW IT WORKS:
 * ============================================================================
 *
 * 1. STATIC INSTANCE VARIABLE (initially null):
 *    - private static AttendanceCache instance;
 *    - This is NOT initialized when the class loads
 *    - It's just a container for the future singleton
 *
 * 2. LAZY CREATION IN getInstance():
 *    if (instance == null) {
 *        instance = new AttendanceCache();  // Create on first call
 *    }
 *    - First time getInstance() is called: creates a new instance
 *    - Subsequent calls: return the existing instance
 *
 * 3. PRIVATE CONSTRUCTOR:
 *    - Prevents direct instantiation like with ConfigurationManager
 *
 * ⚠️ THREAD SAFETY WARNING ⚠️
 *    This basic implementation is NOT thread-safe!
 *    If 2+ threads call getInstance() simultaneously:
 *    - Both threads might see instance == null
 *    - Both threads create new instances
 *    - You end up with 2+ instances (breaks Singleton guarantee)
 *
 *    For thread-safe lazy initialization, use DatabaseManager pattern instead.
 *
 * ============================================================================
 * WHEN TO USE LAZY INITIALIZATION:
 * ============================================================================
 *
 * ✓ When resource is expensive (memory/CPU intensive)
 * ✓ When resource might never be used
 * ✓ When initialization might fail (delay failure until needed)
 * ✓ In single-threaded scenarios
 *
 * ✗ In multi-threaded environments (without synchronization)
 * ✗ When resource MUST exist from startup
 * ✗ When initialization failure is critical
 *
 * ============================================================================
 * REAL-WORLD SCENARIO:
 * ============================================================================
 *
 * Attendance tracking is a university-wide feature, but:
 * - Many classes might run before any attendance is checked
 * - In a system with 500 courses, we might not check all immediately
 * - Attendance data could be HUGE (years of records)
 *
 * So lazy loading makes sense:
 * - Don't load attendance data until first request
 * - Save memory if attendance isn't needed in this session
 * - Fail only when someone actually needs attendance
 *
 * Example:
 * - 9:00 AM: System starts, no AttendanceCache created
 * - 9:30 AM: Professor checks attendance first time
 * - 9:30:01 AM: AttendanceCache created on demand
 * - 10:00 AM: Another professor checks attendance
 * - 10:00:01 AM: Reuses same cache instance (no creation)
 *
 * ============================================================================
 */
public class AttendanceCache {

    /**
     * UNINITIALIZED INSTANCE VARIABLE
     *
     * Note: It's 'null' initially, not the same as ConfigurationManager's INSTANCE.
     * The initialization is DEFERRED until getInstance() is first called.
     */
    private static AttendanceCache instance;

    /**
     * PRIVATE CONSTRUCTOR
     *
     * Just like ConfigurationManager, prevents external instantiation.
     * But this constructor is called later (on first getInstance() call),
     * not immediately when the class loads.
     */
    private AttendanceCache() {
        System.out.println("[LAZY-INIT] Attendance Cache Created - Lazy Initialization");
        System.out.println("[LAZY-INIT] Loading attendance records from database...");
        System.out.println("[LAZY-INIT] Cached " + getRecordCount() + " attendance records");
    }

    /**
     * PUBLIC ACCESSOR WITH LAZY INITIALIZATION
     *
     * This method implements the lazy loading logic:
     * 1. Check if instance exists
     * 2. If null, create it (and call constructor)
     * 3. Return the instance
     *
     * ⚠️ NOT THREAD-SAFE ⚠️
     * In a multi-threaded environment, use synchronized version (see DatabaseManager)
     *
     * @return The singleton instance (created on first call)
     */
    public static AttendanceCache getInstance() {
        // This check is not atomic in multi-threaded environments
        if (instance == null) {
            // Two threads might BOTH reach here before either sets instance
            // Result: multiple instances (Singleton pattern broken!)
            instance = new AttendanceCache();
        }
        return instance;
    }

    /**
     * Load attendance records from database
     */
    public void loadAttendance() {
        System.out.println("\n========== LOADING ATTENDANCE ==========");
        System.out.println("Querying database for attendance records...");
        System.out.println("Retrieved records: " + getRecordCount());
        System.out.println("Sorting by date...");
        System.out.println("Cache populated successfully");
        System.out.println("========================================\n");
    }

    /**
     * Get total cached records
     */
    public int getRecordCount() {
        return 15847; // Simulated: ~16,000 attendance records
    }

    /**
     * Mark student attendance
     */
    public void markAttendance(String studentId, String courseId, boolean present) {
        String status = present ? "PRESENT" : "ABSENT";
        System.out.println("[CACHE] Marked attendance: Student=" + studentId +
                ", Course=" + courseId + ", Status=" + status);
    }

    /**
     * Get attendance record for a student
     */
    public String getAttendancePercentage(String studentId) {
        return "Student " + studentId + " has 87% attendance"; // Simulated
    }

    /**
     * Demonstrate that only one instance exists
     */
    public static void validateSingleInstance() {
        AttendanceCache cache1 = getInstance();
        AttendanceCache cache2 = getInstance();

        if (cache1 == cache2) {
            System.out.println("[SINGLETON] ✓ Valid: Both references point to same instance");
        } else {
            System.out.println("[SINGLETON] ✗ Invalid: Multiple instances created!");
        }
    }
}

