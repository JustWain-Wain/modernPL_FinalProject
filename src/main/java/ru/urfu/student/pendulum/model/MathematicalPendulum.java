package ru.urfu.student.pendulum.model;

import java.util.Objects;


public final class MathematicalPendulum extends Oscillator {
    private final double length;
    private final double gravity;

    public MathematicalPendulum(String name, double length, double gravity) {
        super(name);
        this.length = requirePositive(length, "Длина нити");
        this.gravity = requirePositive(gravity, "Ускорение свободного падения");
    }

    public double getLength() {
        return length;
    }

    public double getGravity() {
        return gravity;
    }

    @Override
    public PendulumType getType() {
        return PendulumType.MATHEMATICAL;
    }

    @Override
    public double calculatePeriod() {
        return 2 * Math.PI * Math.sqrt(length / gravity);
    }

    @Override
    public String toString() {
        return String.format(
                "MathematicalPendulum{name='%s', l=%.2f м, g=%.2f м/с^2, T=%.2f с}",
                getName(), length, gravity, calculatePeriod());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        MathematicalPendulum that = (MathematicalPendulum) o;
        return Double.compare(length, that.length) == 0
                && Double.compare(gravity, that.gravity) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), length, gravity);
    }
}
