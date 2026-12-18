package ru.urfu.student.pendulum.repository;

import ru.urfu.student.pendulum.model.OscillationResult;

import java.util.List;


public interface ExperimentRepository {
    List<OscillationResult> load();
    void save(List<OscillationResult> results);
}
