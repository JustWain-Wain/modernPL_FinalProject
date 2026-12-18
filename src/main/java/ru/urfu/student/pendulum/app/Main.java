package ru.urfu.student.pendulum.app;

import ru.urfu.student.pendulum.exception.PersistenceException;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.repository.JsonExperimentRepository;
import ru.urfu.student.pendulum.service.MeasurementJournal;

import java.nio.file.Path;


public final class Main {
    private static final Path JOURNAL_FILE = Path.of("data", "measurements.json");

    private Main() {}

    public static void main(String[] args) {
        try (ConsoleIO io = new ConsoleIO(System.in, System.out)) {
            MeasurementJournal journal = openJournal(io);
            new ConsoleApplication(io, journal).run();
        }
    }

    private static MeasurementJournal openJournal(ConsoleIO io) {
        JsonExperimentRepository repository = new JsonExperimentRepository(JOURNAL_FILE);
        MeasurementJournal journal = new MeasurementJournal(repository);

        io.println("Хранилище журнала: " + repository.getFile().toAbsolutePath());
        try {
            int restored = journal.load();
            io.println("Восстановлено результатов из JSON: " + restored + ".");
        } catch (PersistenceException e) {
            io.println("Не удалось загрузить журнал измерений: " + e.getMessage());
            io.println("Программа продолжит работу с пустым журналом; "
                    + "при следующем сохранении файл будет перезаписан.");
        }
        return journal;
    }
}
