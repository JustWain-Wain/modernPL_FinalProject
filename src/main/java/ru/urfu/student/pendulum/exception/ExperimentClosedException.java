package ru.urfu.student.pendulum.exception;


public class ExperimentClosedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ExperimentClosedException(String message) {
        super(message);
    }
}
