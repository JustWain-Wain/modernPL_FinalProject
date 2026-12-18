package ru.urfu.student.pendulum.app;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;


public enum MenuOption {
    ABOUT(1, "Информация о программе"),
    DEVELOPER(2, "Информация о разработчике"),
    CALCULATE_PERIOD(3, "Посчитать период колебаний"),
    OOP_DEMO(4, "Демонстрация ООП, массива и записи"),
    SORTING_DEMO(5, "Сортировка массива и коллекций"),
    EXPERIMENT_DEMO(6, "Журнал эксперимента (свои исключения)"),
    EXCEPTION_DEMO(7, "Демонстрация обработки исключений"),
    MEASUREMENT_JOURNAL(8, "Журнал измерений (JSON-хранилище)"),
    EXIT(9, "Выход");

    private final int number;
    private final String title;

    MenuOption(int number, String title) {
        this.number = number;
        this.title = title;
    }

    public int number() {
        return number;
    }

    public String title() {
        return title;
    }

    public static Optional<MenuOption> fromNumber(int number) {
        return Arrays.stream(values())
                .filter(option -> option.number == number)
                .findFirst();
    }

    public static String menuText() {
        return Arrays.stream(values())
                .map(option -> "  " + option.number + ". " + option.title)
                .collect(Collectors.joining(System.lineSeparator()));
    }
}
