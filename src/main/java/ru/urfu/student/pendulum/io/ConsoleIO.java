package ru.urfu.student.pendulum.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Objects;


public final class ConsoleIO implements AutoCloseable {
    private static final String PROMPT_SUFFIX = " > ";

    private final BufferedReader reader;
    private final PrintWriter writer;

    public ConsoleIO(InputStream input, OutputStream output) {
        Objects.requireNonNull(input, "Поток ввода не может быть null.");
        Objects.requireNonNull(output, "Поток вывода не может быть null.");
        this.reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.writer = new PrintWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8), true);
    }

    public void println(String message) {
        writer.println(message);
    }

    public void println() {
        writer.println();
    }

    public void print(String message) {
        writer.print(message);
        writer.flush();
    }

    public void printf(String format, Object... args) {
        writer.printf(format, args);
        writer.flush();
    }

    public String readLine(String prompt) {
        if (!prompt.isEmpty()) {
            print(prompt + PROMPT_SUFFIX);
        }
        try {
            String line = reader.readLine();
            if (line == null) {
                throw new NoSuchElementException("Поток ввода завершён.");
            }
            return line.trim();
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения из консоли: " + e.getMessage(), e);
        }
    }


    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                println("Ошибка: «" + line + "» не является целым числом. Повторите ввод.");
            }
        }
    }

    public int readIntInRange(String prompt, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Минимум не может быть больше максимума.");
        }
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            println("Ошибка: число должно быть в диапазоне от " + min + " до " + max + ".");
        }
    }


    public double readPositiveDouble(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                double value = Double.parseDouble(line.replace(',', '.'));
                if (Double.isFinite(value) && value > 0) {
                    return value;
                }
                println("Ошибка: значение должно быть положительным конечным числом.");
            } catch (NumberFormatException e) {
                println("Ошибка: «" + line + "» не является числом. Используйте точку или запятую.");
            }
        }
    }

    @Override
    public void close() {
        writer.flush();
    }
}
