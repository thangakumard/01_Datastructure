package builder;

public class BuilderDemo {

    public static void main(String[] args) {
        Waiter waiter = new Waiter();

        waiter.setBuilder(new MargheritaPizzaBuilder());
        Pizza margherita = waiter.constructPizza();
        System.out.println(margherita);

        waiter.setBuilder(new PepperoniPizzaBuilder());
        Pizza pepperoni = waiter.constructPizza();
        System.out.println(pepperoni);
    }
}
