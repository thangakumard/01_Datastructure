package abstractfactory;

public class AbstractFactoryDemo {

    /** Client code: works only with GUIFactory/Button/Checkbox, never concrete classes. */
    static class Application {
        private final Button button;
        private final Checkbox checkbox;

        Application(GUIFactory factory) {
            this.button = factory.createButton();
            this.checkbox = factory.createCheckbox();
        }

        void renderUI() {
            button.render();
            checkbox.render();
        }
    }

    public static void main(String[] args) {
        String os = System.getProperty("os.name", "").toLowerCase();
        GUIFactory factory = os.contains("mac") ? new MacFactory() : new WindowsFactory();

        Application app = new Application(factory);
        app.renderUI();
    }
}
