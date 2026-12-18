package ru.urfu.student.pendulum.demo;

import ru.urfu.student.pendulum.exception.ExperimentClosedException;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.SpringPendulum;
import ru.urfu.student.pendulum.service.Experiment;

import java.util.Objects;

public final class ExperimentDemo {
    private final ConsoleIO io;

    public ExperimentDemo(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
    }

    public void run() {
        successfulExperiment();
        emptyExperiment();
        duplicateExperiment();
    }

    private void successfulExperiment() {
        Experiment experiment = new Experiment("Сравнение маятников");
        io.println("- Эксперимент «" + experiment.getTitle() + "» создан, состояние: открыт.");

        try {
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник на Земле", 1.0, 9.81)));
            experiment.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 0.5, 20)));

            io.println("  Добавленные результаты:");
            for (OscillationResult result : experiment.results()) {
                io.println("    " + result.describe());
            }

            io.printf("  Средний период: %.3f с%n", experiment.averagePeriod());
            io.println("  Самый быстрый: " + experiment.fastest().describe());

            experiment.close();
            io.println("  Эксперимент закрыт.");

            io.println("  Пробуем добавить результат в закрытый эксперимент:");
            experiment.addResult(OscillationResult.of(
                    new MathematicalPendulum("Маятник на Луне", 1.0, 1.62)));
        } catch (ExperimentClosedException e) {
            io.println("  [ExperimentClosedException] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            io.println("  [IllegalArgumentException] " + e.getMessage());
        }
    }

    private void emptyExperiment() {
        io.println("- Статистика пустого эксперимента:");
        Experiment empty = new Experiment("Пустой эксперимент");
        try {
            empty.averagePeriod();
        } catch (IllegalStateException e) {
            io.println("  [IllegalStateException] " + e.getMessage());
        }
    }

    private void duplicateExperiment() {
        io.println("- Повторный результат для того же маятника:");
        Experiment duplicates = new Experiment("Повторные измерения");
        try {
            duplicates.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 0.5, 20)));
            duplicates.addResult(OscillationResult.of(
                    new SpringPendulum("Пружина", 1.0, 10)));
        } catch (IllegalArgumentException e) {
            io.println("  [IllegalArgumentException] " + e.getMessage());
        }
    }
}
