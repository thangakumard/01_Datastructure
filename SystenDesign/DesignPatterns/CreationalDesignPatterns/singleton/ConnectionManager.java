package singleton;

/**
 * Thread-safe Singleton using double-checked locking.
 * Represents a single, shared connection manager for the whole application.
 */
public class ConnectionManager {

    private static volatile ConnectionManager instance;

    private int activeConnections;

    // Private constructor prevents instantiation from outside this class.
    private ConnectionManager() {
        this.activeConnections = 0;
    }

    public static ConnectionManager getInstance() {
        if (instance == null) {                       // first check (no locking)
            synchronized (ConnectionManager.class) {
                if (instance == null) {                // second check (with locking)
                    instance = new ConnectionManager();
                }
            }
        }
        return instance;
    }

    public synchronized void openConnection() {
        activeConnections++;
    }

    public synchronized void closeConnection() {
        if (activeConnections > 0) {
            activeConnections--;
        }
    }

    public synchronized int getActiveConnections() {
        return activeConnections;
    }
}
