package ru.urfu.student.pendulum.app;

import ru.urfu.student.pendulum.demo.ExceptionDemo;
import ru.urfu.student.pendulum.demo.ExperimentDemo;
import ru.urfu.student.pendulum.demo.PolymorphismDemo;
import ru.urfu.student.pendulum.demo.SortingDemo;
import ru.urfu.student.pendulum.io.ConsoleIO;
import ru.urfu.student.pendulum.service.JournalMenuService;
import ru.urfu.student.pendulum.service.MeasurementJournal;
import ru.urfu.student.pendulum.service.PeriodCalculationService;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

public final class ConsoleApplication {
    private static final String TITLE = """
            ==========================================
               Лаборатория колебаний маятников
            ==========================================""";

    private static final String DEVELOPER = "Разработчик: Багриновский Георгий Олегович, РИ-250911";

    private static final String ABOUT = """
            Программа рассчитывает период и частоту колебаний математического
            и пружинного маятников, ведёт журнал измерений и сохраняет его
            в JSON-файл. Данные вводятся в консоли.""";

    private final ConsoleIO io;
    private final PeriodCalculationService calculationService;
    private final JournalMenuService journalMenuService;
    private final PolymorphismDemo polymorphismDemo;
    private final SortingDemo sortingDemo;
    private final ExperimentDemo experimentDemo;
    private final ExceptionDemo exceptionDemo;

    public ConsoleApplication(ConsoleIO io, MeasurementJournal journal) {
        this.io = Objects.requireNonNull(io, "Консоль не может быть null.");
        Objects.requireNonNull(journal, "Журнал не может быть null.");

        this.calculationService = new PeriodCalculationService(io, journal);
        this.journalMenuService = new JournalMenuService(io, journal);
        this.polymorphismDemo = new PolymorphismDemo(io);
        this.sortingDemo = new SortingDemo(io);
        this.experimentDemo = new ExperimentDemo(io);
        this.exceptionDemo = new ExceptionDemo(io);
    }

    public void run() {
        io.println(TITLE);

        try {
            boolean running = true;
            while (running) {
                io.println();
                io.println("Выберите действие:");
                io.println(MenuOption.menuText());

                int number = io.readInt("Пункт меню");
                Optional<MenuOption> selected = MenuOption.fromNumber(number);
                if (selected.isEmpty()) {
                    io.println("Некорректный ввод: пункта с номером " + number + " нет.");
                    continue;
                }
                running = execute(selected.get());
            }
        } catch (NoSuchElementException e) {
            io.println();
            io.println("Ввод завершён. Работа программы остановлена.");
        }
    }


    private boolean execute(MenuOption option) {
        switch (option) {
            case ABOUT -> io.println(ABOUT);
            case DEVELOPER -> io.println(DEVELOPER);
            case CALCULATE_PERIOD -> calculationService.run();
            case OOP_DEMO -> polymorphismDemo.run();
            case SORTING_DEMO -> sortingDemo.run();
            case EXPERIMENT_DEMO -> experimentDemo.run();
            case EXCEPTION_DEMO -> exceptionDemo.run();
            case MEASUREMENT_JOURNAL -> journalMenuService.run();
            case EXIT -> {
                io.println("До свидания!");
                return false;
            }
        }
        return true;
    }
}
