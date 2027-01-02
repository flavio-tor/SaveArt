package view;

import utility.ConfigManager;

public final class NavigatorFactory {

    private NavigatorFactory() {}

    public static Navigator createNavigator() {
        if ("GUI".equalsIgnoreCase(ConfigManager.getProperty("ui.type", "CLI"))) {
            System.out.println("[INFO] GUI not implemented yet, starting the CLI");
        }
        return new NavigatorCLI();
    }
}