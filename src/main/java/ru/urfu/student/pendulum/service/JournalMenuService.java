package ru.urfu.student.pendulum.service;

import ru.urfu.student.pendulum.exception.PersistenceException;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.model.OscillationResult;
import ru.urfu.student.pendulum.model.SpringPendulum;

import java.util.List;
import java.util.Objects;


public final class JournalMenuService {
    private static final int SHOW = 1;
    private static final int ADD_DEMO = 2;
    private static final int CLEAR = 3;
    private static final int BACK = 4;

    private static final String MENU = """
            --- Журнал измерений ---
            1. Показать сохранённые результаты
            2. Добавить демонстрационный результат
            3. Очистить журнал
            4. Вернуться в главное меню""";

    private final ConsoleIO io;
    private final MeasurementJournal journal;

    public JournalMenuService(ConsoleIO io, MeasurementJournal journal) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
        this.journal = Objects.requireNonNull(journal, "Журнал не может быть null.");
    }

    public void run() {
        boolean running = true;
        while (running) {
            io.println();
            io.println(MENU);
            int choice = io.readIntInRange("Пункт меню", SHOW, BACK);

            switch (choice) {
                case SHOW -> showResults();
                case ADD_DEMO -> addDemoResult();
                case CLEAR -> clearJournal();
                case BACK -> running = false;
                default -> throw new IllegalStateException("Неизвестный пункт меню журнала: " + choice);
            }
        }
    }

    private void showResults() {
        List<OscillationResult> saved = journal.results();
        if (saved.isEmpty()) {
            io.println("Журнал пуст: сохранённых результатов нет.");
            return;
        }

        io.println("Сохранённые результаты (" + saved.size() + "):");
        for (int i = 0; i < saved.size(); i++) {
            io.printf("  %2d. %s%n", i + 1, saved.get(i).describe());
        }
    }

    private void addDemoResult() {
        OscillationResult result = OscillationResult.of(
                new SpringPendulum("Тестовая пружина (JSON)", 0.5, 20));
        save(result);
    }

    private void save(OscillationResult result) {
        try {
            journal.add(result);
            io.println("Результат записан в JSON-журнал. Всего записей: " + journal.size() + ".");
        } catch (PersistenceException e) {
            io.println("Не удалось сохранить результат: " + e.getMessage());
        }
    }

    private void clearJournal() {
        if (journal.size() == 0) {
            io.println("Журнал уже пуст.");
            return;
        }
        try {
            journal.clear();
            io.println("Журнал очищен, JSON-файл перезаписан.");
        } catch (PersistenceException e) {
            io.println("Не удалось очистить журнал: " + e.getMessage());
        }
    }
}
