package builder;

/** Director: knows the order of construction steps, not the details of any pizza. */
public class Waiter {
    private PizzaBuilder builder;

    public void setBuilder(PizzaBuilder builder) {
        this.builder = builder;
    }

    public Pizza constructPizza() {
        builder.buildDough();
        builder.buildSauce();
        builder.buildTopping();
        return builder.getResult();
    }
}
