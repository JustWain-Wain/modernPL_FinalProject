package ru.urfu.student.pendulum.demo;

import ru.urfu.student.pendulum.exception.ExperimentClosedException;
import ru.urfu.student.pendulum.exception.PendulumCreationException;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.PendulumType;
import ru.urfu.student.pendulum.model.SpringPendulum;
import ru.urfu.student.pendulum.service.Experiment;
import ru.urfu.student.pendulum.service.PendulumFactory;

import java.util.Objects;

public final class ExceptionDemo {
    private final ConsoleIO io;

    public ExceptionDemo(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
    }

    public void run() {
        numberFormatException();
        illegalArgumentException();
        pendulumCreationException();
        experimentClosedException();
        unknownPendulumType();
        io.println("Все исключения обработаны, программа продолжает работу.");
    }

    private void numberFormatException() {
        io.println("1) NumberFormatException — разбор числа из строки:");
        String raw = "abc";
        try {
            double value = Double.parseDouble(raw.replace(',', '.'));
            io.println("  Получено число: " + value);
        } catch (NumberFormatException e) {
            io.println("  [NumberFormatException] «" + raw + "» не является числом.");
            io.println("  Сообщение: " + e.getMessage());
        }
    }

    private void illegalArgumentException() {
        io.println("2) IllegalArgumentException — параметры предметной области:");
        try {
            new SpringPendulum("Пружина", -1, 10);
        } catch (IllegalArgumentException e) {
            io.println("  [IllegalArgumentException] " + e.getMessage());
        }
    }

    private void pendulumCreationException() {
        io.println("3) PendulumCreationException (checked) — операция фабрики:");
        try {
            PendulumFactory.create(PendulumType.SPRING, "Некорректная пружина", -5, 10);
        } catch (PendulumCreationException e) {
            io.println("  [PendulumCreationException] " + e.getMessage());
            io.println("  Причина: " + e.getCause().getMessage());
        }
    }

    private void experimentClosedException() {
        io.println("4) ExperimentClosedException (unchecked) — состояние эксперимента:");
        Experiment experiment = new Experiment("Закрытый эксперимент");
        experiment.close();
        try {
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник", 1.0, 9.81)));
        } catch (ExperimentClosedException e) {
            io.println("  [ExperimentClosedException] " + e.getMessage());
        }
    }

    private void unknownPendulumType() {
        io.println("5) IllegalArgumentException — неизвестный тип маятника:");
        try {
            PendulumType.fromMenuNumber(99);
        } catch (IllegalArgumentException e) {
            io.println("  [IllegalArgumentException] " + e.getMessage());
        }
    }
}
