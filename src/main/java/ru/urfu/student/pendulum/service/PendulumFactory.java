package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.exception.PendulumCreationException;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.PendulumType;
import ru.urfu.student.pendulum.model.SpringPendulum;


public final class PendulumFactory {

    private PendulumFactory() {}

    public static Oscillator create(PendulumType type, String name, double first, double second)
            throws PendulumCreationException {
        if (type == null) {
            throw new PendulumCreationException("Не указан тип маятника.");
        }
        try {
            return switch (type) {
                case MATHEMATICAL -> new MathematicalPendulum(name, first, second);
                case SPRING -> new SpringPendulum(name, first, second);
            };
        } catch (IllegalArgumentException e) {
            throw new PendulumCreationException(
                    "Не удалось создать «" + name + "» (" + type.title() + "): " + e.getMessage(), e);
        }
    }

    public static Oscillator create(PendulumType type, double first, double second)
            throws PendulumCreationException {
        return create(type, type == null ? "Маятник" : type.title(), first, second);
    }

    public static MathematicalPendulum mathematical(String name, double length, double gravity)
            throws PendulumCreationException {
        try {
            return new MathematicalPendulum(name, length, gravity);
        } catch (IllegalArgumentException e) {
            throw new PendulumCreationException(
                    "Не удалось создать математический маятник: " + e.getMessage(), e);
        }
    }

    public static SpringPendulum spring(String name, double mass, double stiffness)
            throws PendulumCreationException {
        try {
            return new SpringPendulum(name, mass, stiffness);
        } catch (IllegalArgumentException e) {
            throw new PendulumCreationException(
                    "Не удалось создать пружинный маятник: " + e.getMessage(), e);
        }
    }
}
