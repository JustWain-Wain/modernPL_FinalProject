package ru.urfu.student.pendulum.demo;

import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.MathematicalPendulum;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.Oscillator;
import ru.urfu.student.pendulum.model.SpringPendulum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


public final class SortingDemo {
    private final ConsoleIO io;

    public SortingDemo(ConsoleIO io) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
    }

    public void run() {
        sortList();
        sortArray();
        sortResults();
    }

    private void sortList() {
        List<Oscillator> oscillators = new ArrayList<>();
        oscillators.add(new SpringPendulum("Пружина (m=0.5, k=20)", 0.5, 20));
        oscillators.add(new MathematicalPendulum("Маятник на Земле", 1.0, 9.81));
        oscillators.add(new MathematicalPendulum("Маятник на Луне", 1.0, 1.62));
        oscillators.add(new SpringPendulum("Мягкая пружина (m=2, k=5)", 2.0, 5));

        io.println("- List<Oscillator> до сортировки:");
        printOscillators(oscillators);

        Collections.sort(oscillators);
        io.println("- После Collections.sort (порядок задаёт Comparable):");
        printOscillators(oscillators);
    }

    private void sortArray() {
        Oscillator[] array = {
                new SpringPendulum("Массив: жёсткая пружина", 1.0, 100),
                new MathematicalPendulum("Массив: длинный маятник", 4.0, 9.81),
                new MathematicalPendulum("Массив: короткий маятник", 0.25, 9.81)
        };

        io.println("- Массив Oscillator[] до Arrays.sort:");
        printOscillators(Arrays.asList(array));

        Arrays.sort(array);
        io.println("- После Arrays.sort (по возрастанию периода):");
        printOscillators(Arrays.asList(array));
    }

    private void sortResults() {
        List<OscillationResult> results = new ArrayList<>();
        results.add(OscillationResult.of(new MathematicalPendulum("Короткий маятник", 0.25, 9.81)));
        results.add(OscillationResult.of(new SpringPendulum("Пружина", 0.5, 20)));
        results.add(OscillationResult.of(new MathematicalPendulum("Длинный маятник", 4.0, 9.81)));

        Collections.sort(results);
        io.println("- Записи OscillationResult после Collections.sort (Comparable записи):");
        printResults(results);

        results.sort(Comparator.comparingDouble(OscillationResult::periodSeconds).reversed());
        io.println("- Те же записи по убыванию периода через Comparator:");
        printResults(results);
    }

    private void printOscillators(List<Oscillator> oscillators) {
        for (Oscillator oscillator : oscillators) {
            io.printf("  %-40s T = %.2f с%n", oscillator.getName(), oscillator.calculatePeriod());
        }
    }

    private void printResults(List<OscillationResult> results) {
        for (OscillationResult result : results) {
            io.println("  " + result.describe());
        }
    }
}
