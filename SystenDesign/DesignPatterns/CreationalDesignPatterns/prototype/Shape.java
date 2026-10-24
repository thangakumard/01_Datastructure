package prototype;

/** Prototype: declares the clone contract shared by all concrete shapes. */
public abstract class Shape implements Cloneable {

    protected String color;

    public Shape() {
    }

    protected Shape(Shape source) {
        if (source != null) {
            this.color = source.color;
        }
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }

    public abstract Shape clone();
}
