package ru.urfu.student.pendulum.model;

import java.util.Objects;

public record OscillationResult(
        PendulumType type,
        String oscillatorName,
        double periodSeconds
) implements Comparable<OscillationResult>, Describable {

    public OscillationResult {
        Objects.requireNonNull(type, "Тип маятника не может быть null.");
        if (oscillatorName == null || oscillatorName.isBlank()) {
            throw new IllegalArgumentException("Название маятника не может быть пустым.");
        }
        if (!(periodSeconds > 0) || !Double.isFinite(periodSeconds)) {
            throw new IllegalArgumentException("Период должен быть положительным конечным числом.");
        }
    }

    public static OscillationResult of(Oscillator oscillator) {
        Objects.requireNonNull(oscillator, "Маятник не может быть null.");
        return new OscillationResult(
                oscillator.getType(),
                oscillator.getName(),
                oscillator.calculatePeriod()
        );
    }

    public double frequencyHz() {
        return 1.0 / periodSeconds;
    }

    @Override
    public int compareTo(OscillationResult other) {
        int byPeriod = Double.compare(periodSeconds, other.periodSeconds);
        if (byPeriod != 0) {
            return byPeriod;
        }
        int byType = type.compareTo(other.type);
        if (byType != 0) {
            return byType;
        }
        return oscillatorName.compareTo(other.oscillatorName);
    }

    @Override
    public String describe() {
        return String.format("%s «%s»: T = %.3f с, ν = %.3f Гц (%s)",
                type.title(), oscillatorName, periodSeconds, frequencyHz(), type.formula());
    }
}
