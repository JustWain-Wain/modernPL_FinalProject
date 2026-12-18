package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.exception.ExperimentClosedException;
import ru.urfu.student.pendulum.model.OscillationResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class Experiment {
    private final String title;
    private final List<OscillationResult> results = new ArrayList<>();
    private boolean closed;

    public Experiment(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название эксперимента не может быть пустым.");
        }
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public boolean isClosed() {
        return closed;
    }

    public void addResult(OscillationResult result) {
        Objects.requireNonNull(result, "Результат не может быть null.");
        if (closed) {
            throw new ExperimentClosedException(
                    "Эксперимент «" + title + "» закрыт: новые результаты добавлять нельзя.");
        }
        boolean duplicate = results.stream()
                .anyMatch(existing -> existing.oscillatorName().equalsIgnoreCase(result.oscillatorName()));
        if (duplicate) {
            throw new IllegalArgumentException(
                    "Результат для «" + result.oscillatorName() + "» уже есть в эксперименте «" + title + "».");
        }
        results.add(result);
    }

    public List<OscillationResult> results() {
        return List.copyOf(results);
    }

    public int size() {
        return results.size();
    }

    public void close() {
        closed = true;
    }

    public double averagePeriod() {
        requireNotEmpty();
        return results.stream()
                .mapToDouble(OscillationResult::periodSeconds)
                .average()
                .orElseThrow();
    }


    public OscillationResult fastest() {
        requireNotEmpty();
        return Collections.min(results);
    }

    private void requireNotEmpty() {
        if (results.isEmpty()) {
            throw new IllegalStateException("В эксперименте «" + title + "» нет результатов.");
        }
    }
}
