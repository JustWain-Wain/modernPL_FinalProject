package ru.urfu.student.pendulum.exception;

public class PendulumCreationException extends Exception {
    private static final long serialVersionUID = 1L;

    public PendulumCreationException(String message) {
        super(message);
    }

    public PendulumCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
