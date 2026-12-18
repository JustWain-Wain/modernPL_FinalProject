package ru.urfu.student.pendulum.demo;

import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.Describable;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.SpringPendulum;

import java.util.Objects;


public final class PolymorphismDemo {
    private final ConsoleIO io;

    public PolymorphismDemo(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
    }

    public void run() {
        demonstrateArrayPolymorphism();
        demonstrateEqualsAndHashCode();
        demonstrateParameterValidation();
        demonstrateRecord();
    }

    private void demonstrateArrayPolymorphism() {
        io.println("- Массив Oscillator[] и полиморфная обработка:");
        Oscillator[] oscillators = {
                new MathematicalPendulum("Маятник на Земле", 1.0, 9.81),
                new SpringPendulum("Пружина", 0.5, 20),
                new MathematicalPendulum("Маятник на Луне", 1.0, 1.62)
        };

        for (Oscillator oscillator : oscillators) {
            io.printf("  %-20s тип: %-22s T = %.2f с%n",
                    oscillator.getName(),
                    oscillator.getType().title(),
                    oscillator.calculatePeriod());
        }
    }

    private void demonstrateEqualsAndHashCode() {
        io.println("- equals и hashCode:");
        Oscillator first = new MathematicalPendulum("Маятник", 1.0, 9.81);
        Oscillator second = new MathematicalPendulum("Маятник", 1.0, 9.81);
        Oscillator third = new MathematicalPendulum("Маятник", 2.0, 9.81);
        Oscillator fourth = new SpringPendulum("Маятник", 1.0, 9.81);

        io.println("  first.equals(second) = " + first.equals(second));
        io.println("  first.equals(third)  = " + first.equals(third));
        io.println("  first.equals(fourth) = " + first.equals(fourth) + " (разные классы)");
        io.println("  first.hashCode() = " + first.hashCode());
        io.println("  second.hashCode() = " + second.hashCode());
    }

    private void demonstrateParameterValidation() {
        io.println("- Проверка параметров (IllegalArgumentException):");
        try {
            new SpringPendulum("Ошибка", -1, 10);
        } catch (IllegalArgumentException e) {
            io.println("  " + e.getMessage());
        }
    }

    private void demonstrateRecord() {
        io.println("- Неизменяемая запись OscillationResult:");
        OscillationResult result = OscillationResult.of(
                new MathematicalPendulum("Маятник на Земле", 1.0, 9.81));

        io.println("  toString(): " + result);
        io.println("  describe(): " + result.describe());
        io.printf("  frequencyHz(): %.3f Гц%n", result.frequencyHz());

        Describable describable = result;
        io.println("  через интерфейс Describable: " + describable.describe());

        try {
            new OscillationResult(result.type(), " ", 1.0);
        } catch (IllegalArgumentException e) {
            io.println("  Проверка компонентов записи: " + e.getMessage());
        }
    }
}
