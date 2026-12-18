package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.exception.PendulumCreationException;
import ru.urfu.student.pendulum.exception.PersistenceException;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.PendulumType;

import java.util.Objects;


public final class PeriodCalculationService {
    private static final String MATHEMATICAL_NAME = "Маятник на нити";
    private static final String SPRING_NAME = "Груз на пружине";

    private final ConsoleIO io;
    private final MeasurementJournal journal;

    public PeriodCalculationService(ConsoleIO io, MeasurementJournal journal) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
        this.journal = Objects.requireNonNull(journal, "Журнал не может быть null.");
    }

    public void run() {
        io.println();
        io.println("Типы маятников: " + PendulumType.menuOptions());
        PendulumType type = readType();

        try {
            Oscillator oscillator = createOscillator(type);
            OscillationResult result = OscillationResult.of(oscillator);

            io.printf("Период колебаний: %.3f с%n", result.periodSeconds());
            io.printf("Частота колебаний: %.3f Гц%n", result.frequencyHz());
            io.println(result.describe());
            save(result);
        } catch (PendulumCreationException e) {
            io.println("Не удалось создать маятник: " + e.getMessage());
            if (e.getCause() != null) {
                io.println("Причина: " + e.getCause().getMessage());
            }
        }
    }

    private PendulumType readType() {
        while (true) {
            int number = io.readInt("Номер типа маятника");
            try {
                return PendulumType.fromMenuNumber(number);
            } catch (IllegalArgumentException e) {
                io.println(e.getMessage());
            }
        }
    }

    private Oscillator createOscillator(PendulumType type) throws PendulumCreationException {
        return switch (type) {
            case MATHEMATICAL -> {
                double length = io.readPositiveDouble("Длина нити l, м");
                double gravity = io.readPositiveDouble("Ускорение свободного падения g, м/с^2");
                yield PendulumFactory.create(type, MATHEMATICAL_NAME, length, gravity);
            }
            case SPRING -> {
                double mass = io.readPositiveDouble("Масса груза m, кг");
                double stiffness = io.readPositiveDouble("Жёсткость пружины k, Н/м");
                yield PendulumFactory.create(type, SPRING_NAME, mass, stiffness);
            }
        };
    }

    private void save(OscillationResult result) {
        try {
            journal.add(result);
            io.println("Результат записан в журнал. Всего записей: " + journal.size() + ".");
        } catch (PersistenceException e) {
            io.println("Не удалось сохранить результат: " + e.getMessage());
        }
    }
}
