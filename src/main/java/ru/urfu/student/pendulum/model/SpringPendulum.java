package ru.urfu.student.pendulum.model;

import java.util.Objects;


public final class SpringPendulum extends Oscillator {
    private final double mass;
    private final double stiffness;

    public SpringPendulum(String name, double mass, double stiffness) {
        super(name);
        this.mass = requirePositive(mass, "Масса");
        this.stiffness = requirePositive(stiffness, "Жёсткость пружины");
    }

    public double getMass() {
        return mass;
    }

    public double getStiffness() {
        return stiffness;
    }

    @Override
    public PendulumType getType() {
        return PendulumType.SPRING;
    }

    @Override
    public double calculatePeriod() {
        return 2 * Math.PI * Math.sqrt(mass / stiffness);
    }

    @Override
    public String toString() {
        return String.format(
                "SpringPendulum{name='%s', m=%.2f кг, k=%.2f Н/м, T=%.2f с}",
                getName(), mass, stiffness, calculatePeriod());
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        SpringPendulum that = (SpringPendulum) o;
        return Double.compare(mass, that.mass) == 0
                && Double.compare(stiffness, that.stiffness) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), mass, stiffness);
    }
}
