package factorymethod;

/**
 * Creator (abstract). Declares the factory method and a template method
 * that uses the product without knowing its concrete type.
 */
public abstract class NotificationFactory {

    protected abstract Notification createNotification();

    public void send(String message) {
        Notification notification = createNotification();
        notification.notifyUser(message);
    }
}
