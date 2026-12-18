package ru.urfu.student.pendulum.model;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum PendulumType {
    MATHEMATICAL(1, "Математический маятник", "T = 2π·√(l / g)"),
    SPRING(2, "Пружинный маятник", "T = 2π·√(m / k)");

    private final int menuNumber;
    private final String title;
    private final String formula;

    PendulumType(int menuNumber, String title, String formula) {
        this.menuNumber = menuNumber;
        this.title = title;
        this.formula = formula;
    }

    public int menuNumber() {
        return menuNumber;
    }

    public String title() {
        return title;
    }

    public String formula() {
        return formula;
    }

    public static PendulumType fromMenuNumber(int menuNumber) {
        return Arrays.stream(values())
                .filter(type -> type.menuNumber == menuNumber)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неизвестный тип маятника: " + menuNumber
                                + ". Допустимые значения: " + menuOptions() + "."));
    }

    public static String menuOptions() {
        return Arrays.stream(values())
                .map(type -> type.menuNumber + " - " + type.title)
                .collect(Collectors.joining(", "));
    }
}
