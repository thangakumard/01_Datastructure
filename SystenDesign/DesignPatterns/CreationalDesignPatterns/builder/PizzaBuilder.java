package builder;

/** Builder interface: declares construction steps common to all pizza variants. */
public interface PizzaBuilder {
    void buildDough();
    void buildSauce();
    void buildTopping();
    Pizza getResult();
}
