package prototype;

public class PrototypeDemo {

    public static void main(String[] args) {
        Circle originalCircle = new Circle(10, "red");
        Circle clonedCircle = originalCircle.clone();
        clonedCircle.setRadius(20);
        clonedCircle.setColor("blue");

        System.out.println("Original: " + originalCircle);
        System.out.println("Clone:    " + clonedCircle);
        // Original remains unchanged even though the clone's fields were modified.

        Rectangle originalRect = new Rectangle(5, 8, "green");
        Rectangle clonedRect = originalRect.clone();
        clonedRect.setWidth(50);

        System.out.println("Original: " + originalRect);
        System.out.println("Clone:    " + clonedRect);
    }
}
