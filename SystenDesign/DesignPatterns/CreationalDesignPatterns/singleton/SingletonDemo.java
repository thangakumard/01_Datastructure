package singleton;

public class SingletonDemo {

    public static void main(String[] args) {
        ConnectionManager first = ConnectionManager.getInstance();
        ConnectionManager second = ConnectionManager.getInstance();

        System.out.println("Same instance? " + (first == second));

        first.openConnection();
        second.openConnection();
        System.out.println("Active connections seen via 'second': " + second.getActiveConnections());
        // Prints 2 because 'first' and 'second' reference the same object.
    }
}
