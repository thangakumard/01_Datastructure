package factorymethod;

public class FactoryMethodDemo {

    public static void main(String[] args) {
        NotificationFactory factory = getFactory("EMAIL");
        factory.send("Your order has shipped.");

        factory = getFactory("SMS");
        factory.send("Your OTP is 482913.");
    }

    // Client code depends only on NotificationFactory, never on concrete classes.
    private static NotificationFactory getFactory(String type) {
        switch (type) {
            case "EMAIL":
                return new EmailNotificationFactory();
            case "SMS":
                return new SMSNotificationFactory();
            default:
                throw new IllegalArgumentException("Unknown notification type: " + type);
        }
    }
}
