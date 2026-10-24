package builder;

/** Concrete Builder for a Margherita pizza. */
public class MargheritaPizzaBuilder implements PizzaBuilder {
    private final Pizza pizza = new Pizza();

    @Override
    public void buildDough() {
        pizza.setDough("thin crust");
    }

    @Override
    public void buildSauce() {
        pizza.setSauce("tomato");
    }

    @Override
    public void buildTopping() {
        pizza.setTopping("mozzarella + basil");
    }

    @Override
    public Pizza getResult() {
        return pizza;
    }
}
