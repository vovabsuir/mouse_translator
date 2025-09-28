package org.example;

import org.example.gui.GuiManager;
import org.example.util.Localization;

import java.util.Locale;

public class Main {
    static {
        Localization.init(Locale.getDefault());
    }

    public static void main(String[] args) {
        GuiManager.initialize(args);
    }
}
