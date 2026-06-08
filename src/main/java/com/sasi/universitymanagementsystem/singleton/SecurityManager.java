package com.sasi.universitymanagementsystem.singleton;

import java.lang.reflect.Constructor;

/**
 * ============================================================================
 * ENUM SINGLETON PATTERN (Most Secure)
 * ============================================================================
 *
 * This is a SecurityManager implemented as an ENUM Singleton.
 * It's the most secure and elegant way to implement the Singleton pattern.
 *
 * ============================================================================
 * WHY ENUM? THE SECURITY ANGLE:
 * ============================================================================
 *
 * Security components must be EXTREMELY protected against:
 *
 * 1. REFLECTION ATTACKS:
 *    Normal singletons can be broken by reflection:
 *
 *    Constructor constructor = ConfigurationManager.class
 *        .getDeclaredConstructor();
 *    constructor.setAccessible(true);
 *    ConfigurationManager fake = constructor.newInstance();
 *    // Now we have 2 instances! Singleton broken!
 *
 *    With Enum:
 *    - Java's reflection API specifically FORBIDS creating enum instances
 *    - Throws: java.lang.IllegalArgumentException
 *    - Cannot be broken by reflection
 *
 * 2. SERIALIZATION ATTACKS:
 *    Some singletons can be broken by serialization:
 *    - Serialize instance to file
 *    - Deserialize from file
 *    - Get different instance
 *
 *    With Enum:
 *    - Java's serialization specifically ensures enums remain singletons
 *    - Deserialization returns the same instance
 *    - Guaranteed by JVM specification
 *
 * 3. CLONE ATTACKS:
 *    Some singletons can be broken by cloning
 *
 *    With Enum:
 *    - Attempting clone() throws CloneNotSupportedException
 *    - Cannot be cloned
 *
 * ============================================================================
 * THE CODE SIMPLICITY:
 * ============================================================================
 *
 * Instead of:
 *     public class SecurityManager {
 *         private static final SecurityManager INSTANCE = new SecurityManager();
 *         private SecurityManager() { }
 *         public static SecurityManager getInstance() { return INSTANCE; }
 *         public void authenticate(String user) { ... }
 *     }
 *
 * We write:
 *     public enum SecurityManager {
 *         INSTANCE;
 *         public void authenticate(String user) { ... }
 *     }
 *
 * Compare:
 * - Old approach: ~15 lines of singleton boilerplate + method
 * - Enum approach: ~5 lines + method
 * - Usage: SecurityManager.INSTANCE.authenticate(...) vs getInstance().authenticate(...)
 *
 * ============================================================================
 * HOW ENUM SINGLETON WORKS:
 * ============================================================================
 *
 * When you write:
 *     public enum SecurityManager { INSTANCE; }
 *
 * Java internally converts this to (conceptually):
 *
 *     public final class SecurityManager extends java.lang.Enum {
 *         public static final SecurityManager INSTANCE;
 *         static {
 *             INSTANCE = new SecurityManager();
 *         }
 *     }
 *
 * Key differences:
 * 1. No public constructor available (unlike normal singletons)
 * 2. Enum constants are created by JVM, not reflection
 * 3. Java special-cases enum serialization/cloning
 * 4. Cannot be subclassed (enum is final)
 *
 * ============================================================================
 * WHEN TO USE ENUM SINGLETON:
 * ============================================================================
 *
 * ✓ Security-sensitive classes (authentication, encryption)
 * ✓ When you need protection against reflection/serialization attacks
 * ✓ Service-level singleton that won't change
 * ✓ Clean, concise code
 * ✓ Modern Java applications (Java 5+)
 *
 * ✗ When you need to extend the singleton (enums are final)
 * ✗ When you need constructor parameters (enums need specific syntax)
 * ✗ When you need lazy initialization (enums load eagerly)
 *
 * ============================================================================
 * REAL-WORLD SCENARIO:
 * ============================================================================
 *
 * University System Security:
 * - Students shouldn't be able to hack authentication
 * - Hackers might try reflection to bypass security
 * - Admin credentials are mission-critical
 * - Serialization attacks could steal session tokens
 *
 * Using Enum SecurityManager guarantees:
 * - Only 1 authentication manager (cannot create fake one via reflection)
 * - Serialization won't create duplicate (cannot access stored session)
 * - No cloning attacks (cannot clone admin credentials)
 * - JVM-level protection (compiler/JVM enforced)
 *
 * If attacker tries:
 *     try {
 *         Constructor c = SecurityManager.class.getDeclaredConstructor();
 *         c.setAccessible(true);
 *         SecurityManager fake = c.newInstance();
 *     } catch (Exception e) {
 *         // Cannot access constructor - Enum protects against this
 *         // java.lang.IllegalArgumentException thrown
 *     }
 *
 * ============================================================================
 */
public enum SecurityManager {

    /**
     * ENUM CONSTANT = SINGLETON INSTANCE
     *
     * Unlike regular singletons, we don't create an instance manually.
     * The enum constant IS the singleton instance.
     * Java JVM creates it automatically when the enum loads.
     *
     * Usage: SecurityManager.INSTANCE.authenticate("user")
     * Not: SecurityManager.getInstance().authenticate("user")
     *
     * This is simpler and cleaner than regular singleton pattern!
     */
    INSTANCE;

    /**
     * ENUM INSTANCE METHODS
     *
     * Each enum constant is an instance, so we can have instance methods
     * just like regular classes.
     */

    /**
     * Enum Constructor (runs once when INSTANCE is created)
     *
     * In an enum, the constructor can be private or package-private
     * (not public - that's automatic protection against reflection)
     *
     * This constructor runs when the enum class is first loaded.
     */
    SecurityManager() {
        System.out.println("[INIT] Security Manager Created - Enum Singleton");
        System.out.println("[INIT] Protected against reflection attacks");
        System.out.println("[INIT] Protected against serialization attacks");
        System.out.println("[INIT] Serialization: PROTECTED (JVM-level)");
        System.out.println("[INIT] Cloning: PROTECTED (JVM-level)");
        System.out.println("[INIT] Reflection: PROTECTED (JVM-level)");
    }

    /**
     * Authenticate a user
     *
     * Usage: SecurityManager.INSTANCE.authenticate("student123")
     * Direct access to enum constant, very clear and simple
     */
    public void authenticate(String userId) {
        System.out.println("\n========== AUTHENTICATION ==========");
        System.out.println("User: " + userId);
        System.out.println("Status: AUTHENTICATED");
        System.out.println("Role: " + getRoleForUser(userId));
        System.out.println("Session Token: SEC_" + System.nanoTime());
        System.out.println("=====================================\n");
    }

    /**
     * Authorize an action
     */
    public boolean authorize(String userId, String action) {
        String role = getRoleForUser(userId);
        boolean allowed;
        switch (role) {
            case "ADMIN":
                allowed = true; // Admin can do anything
                break;
            case "PROFESSOR":
                allowed = !action.equals("DELETE_USER");
                break;
            case "STUDENT":
                allowed = action.equals("VIEW_GRADES") || action.equals("MARK_ATTENDANCE");
                break;
            default:
                allowed = false;
        }

        System.out.println("[AUTH] User: " + userId + ", Action: " + action +
                ", Allowed: " + allowed);
        return allowed;
    }

    /**
     * Get user role
     */
    private String getRoleForUser(String userId) {
        switch (userId) {
            case "admin":
                return "ADMIN";
            case "prof":
                return "PROFESSOR";
            case "student":
                return "STUDENT";
            default:
                return "GUEST";
        }
    }

    /**
     * Check if user has specific permission
     */
    public boolean hasPermission(String userId, String permission) {
        String role = getRoleForUser(userId);
        switch (role) {
            case "ADMIN":
                return true;
            case "PROFESSOR":
                return !permission.equals("DELETE_UNIVERSITY");
            case "STUDENT":
                return permission.equals("VIEW_MARKS") || permission.equals("VIEW_SCHEDULE");
            default:
                return false;
        }
    }

    /**
     * Logout user
     */
    public void logout(String userId) {
        System.out.println("[LOGOUT] User " + userId + " logged out successfully");
    }

    /**
     * Demonstrate security protection
     */
    public static void demonstrateEnumSecurity() {
        System.out.println("\n========== ENUM SINGLETON SECURITY ==========");
        System.out.println("Testing reflection attack...\n");

        try {
            // This is what a hacker might try
            Constructor<?> constructor = SecurityManager.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object result = constructor.newInstance();

            System.out.println("✗ ERROR: Reflection attack succeeded (shouldn't happen!)");
        } catch (Exception e) {
            System.out.println("✓ Reflection attack BLOCKED: " + e.getClass().getSimpleName());
            System.out.println("  Message: " + e.getMessage());
            System.out.println("  Java/JVM prevents reflection on enum constructors");
        }

        System.out.println("\n============================================");
        System.out.println("Enum Singleton is protected at JVM level!");
        System.out.println("Cannot be broken by:");
        System.out.println("  ✓ Reflection attacks");
        System.out.println("  ✓ Serialization attacks");
        System.out.println("  ✓ Cloning attacks");
        System.out.println("============================================\n");
    }

    /**
     * Demonstrate that only one instance exists
     */
    public static void demonstrateEnumSingleton() {
        System.out.println("\n========== ENUM SINGLETON VERIFICATION ==========");

        SecurityManager mgr1 = SecurityManager.INSTANCE;
        SecurityManager mgr2 = SecurityManager.INSTANCE;

        System.out.println("mgr1 reference: " + System.identityHashCode(mgr1));
        System.out.println("mgr2 reference: " + System.identityHashCode(mgr2));

        if (mgr1 == mgr2) {
            System.out.println("\n✓ Both references are the SAME object");
            System.out.println("✓ Enum singleton working correctly");
        } else {
            System.out.println("\n✗ ERROR: Different objects!");
        }

        System.out.println("==================================================\n");
    }
}

