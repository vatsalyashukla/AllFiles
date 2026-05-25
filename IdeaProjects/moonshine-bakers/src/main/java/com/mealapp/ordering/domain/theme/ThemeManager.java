package com.mealapp.ordering.domain.theme;

public class ThemeManager implements Theme {

    private static ThemeManager instance;
    private ThemeType currentTheme;

    private ThemeManager() {
        this.currentTheme = ThemeType.LIGHT;
    }

    public static synchronized ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public void setTheme(ThemeType theme) {
        this.currentTheme = theme;
    }

    public ThemeType getTheme() {
        return this.currentTheme;
    }

    @Override
    public String getName() {
        return this.currentTheme.name();
    }
}
