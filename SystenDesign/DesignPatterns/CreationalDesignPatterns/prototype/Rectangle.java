package prototype;

/**
 * Concrete Prototype. Width/height are primitives (safe to copy directly),
 * but "color" is inherited as a String, which is immutable in Java, so a
 * field-by-field copy is safe here too. If color were a mutable custom
 * object instead, clone() would need to explicitly copy it as well
 * (deep copy) instead of just copying the reference (shallow copy).
 */
public class Rectangle extends Shape {

    private int width;
    private int height;

    public Rectangle(int width, int height, String color) {
        this.width = width;
        this.height = height;
        this.color = color;
    }

    private Rectangle(Rectangle source) {
        super(source);
        this.width = source.width;
        this.height = source.height;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public Rectangle clone() {
        return new Rectangle(this);
    }

    @Override
    public String toString() {
        return "Rectangle[width=" + width + ", height=" + height + ", color=" + color + "]";
    }
}
