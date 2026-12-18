package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.repository.ExperimentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public final class MeasurementJournal {
    private final ExperimentRepository repository;
    private final List<OscillationResult> results = new ArrayList<>();

    public MeasurementJournal(ExperimentRepository repository) {
        this.repository = Objects.requireNonNull(
                repository, "Хранилище результатов не может быть null.");
    }

    public int load() {
        List<OscillationResult> loaded = List.copyOf(repository.load());
        results.clear();
        results.addAll(loaded);
        return results.size();
    }

    public List<OscillationResult> results() {
        return List.copyOf(results);
    }

    public int size() {
        return results.size();
    }

    public void add(OscillationResult result) {
        Objects.requireNonNull(result, "Результат не может быть null.");

        results.add(result);
        try {
            repository.save(List.copyOf(results));
        } catch (RuntimeException e) {
            results.removeLast();
            throw e;
        }
    }

    public void clear() {
        repository.save(List.of());
        results.clear();
    }
}
