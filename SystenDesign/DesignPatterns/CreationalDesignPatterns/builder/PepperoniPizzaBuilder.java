package builder;

/** Concrete Builder for a Pepperoni pizza. */
public class PepperoniPizzaBuilder implements PizzaBuilder {
    private final Pizza pizza = new Pizza();

    @Override
    public void buildDough() {
        pizza.setDough("thick crust");
    }

    @Override
    public void buildSauce() {
        pizza.setSauce("spicy tomato");
    }

    @Override
    public void buildTopping() {
        pizza.setTopping("pepperoni + extra cheese");
    }

    @Override
    public Pizza getResult() {
        return pizza;
    }
}
