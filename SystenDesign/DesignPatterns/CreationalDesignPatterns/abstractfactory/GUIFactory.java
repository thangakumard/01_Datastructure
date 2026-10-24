package abstractfactory;

/** Abstract Factory: declares creation methods for each product in the family. */
public interface GUIFactory {
    Button createButton();
    Checkbox createCheckbox();
}
