package prototype;

/** Concrete Prototype. */
public class Circle extends Shape {

    private int radius;

    public Circle(int radius, String color) {
        this.radius = radius;
        this.color = color;
    }

    private Circle(Circle source) {
        super(source);
        this.radius = source.radius;
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public int getRadius() {
        return radius;
    }

    @Override
    public Circle clone() {
        return new Circle(this);
    }

    @Override
    public String toString() {
        return "Circle[radius=" + radius + ", color=" + color + "]";
    }
}
