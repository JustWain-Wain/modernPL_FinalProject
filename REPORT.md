# Отчёт по итоговому проекту «Лаборатория колебаний маятников»

## 1. Предметная область

Программа моделирует два вида колебательных систем:

| Тип | Параметры | Формула периода |
|---|---|---|
| Математический маятник | длина нити `l`, ускорение свободного падения `g` | `T = 2π·√(l / g)` |
| Пружинный маятник | масса груза `m`, жёсткость пружины `k` | `T = 2π·√(m / k)` |

Пользователь вводит параметры в консоли, получает период и частоту колебаний.
Все измерения можно сохранять в журнал, который хранится в JSON-файле
`data/measurements.json` и восстанавливается при следующем запуске.

Дополнительно в программе есть демонстрационные режимы: полиморфизм и запись,
сортировка массива и коллекций, работа с собственными исключениями.

## 2. Соответствие требованиям

| Требование | Где реализовано |
|---|---|
| Не менее 10 классов | 24 файла: 19 классов (включая абстрактный `Oscillator`), 2 перечисления, 1 запись и 2 интерфейса |
| Минимум 3 пакета, не `org.example` | 7 пакетов внутри `ru.urfu.student.pendulum` |
| Одно перечисление (enum) | `model.PendulumType`, `app.MenuOption` |
| Одна запись (record) | `model.OscillationResult` |
| Массив или Collection API | `Oscillator[]` в `PolymorphismDemo`; `List`, `ArrayList`, `Collections.sort`, `Arrays.sort`, `Comparator` в `SortingDemo`, `Experiment`, `MeasurementJournal` |
| Инкапсуляция | Приватные поля и валидация в конструкторах всех доменных классов, доступ только через методы |
| Наследование | `Oscillator` → `MathematicalPendulum`, `SpringPendulum` |
| Полиморфизм | Абстрактные `calculatePeriod()`, `getType()`, `describe()`; массив базового типа в демонстрации |
| Исключения | Собственные `PendulumCreationException` (checked), `ExperimentClosedException`, `PersistenceException` (unchecked); стандартные `IllegalArgumentException`, `IllegalStateException`, `NoSuchElementException`, `NumberFormatException` |
| Библиотека ввода/вывода | `java.io` (`BufferedReader`, `InputStreamReader`, `PrintWriter`, `OutputStreamWriter`), `java.nio.file` (`Path`, `Files`) |
| Консольный интерфейс | `app.ConsoleApplication`, `app.MenuOption`, `io.ConsoleIO` |
| Проверка корректности ввода | `io.ConsoleIO`: повторный запрос при неверном числе, проверка диапазона, проверка положительного конечного числа |
| Иерархия классов предметной области | `Oscillator` и два его наследника, `Experiment`, `OscillationResult` |
| Разделение обязанностей | Слои `app` → `service`/`demo` → `model`/`repository`/`io` |
| Соглашения об именовании | Классы `UpperCamelCase`, методы/переменные `lowerCamelCase`, константы `UPPER_SNAKE_CASE`, пакеты строчными буквами |

## 3. Структура проекта

```
src/main/java/ru/urfu/student/pendulum/
├── app/                         слой приложения (точка входа и меню)
│   ├── Main.java                запуск, сборка зависимостей, загрузка журнала
│   ├── ConsoleApplication.java  цикл главного меню, диспетчеризация команд
│   └── MenuOption.java          enum пунктов меню (номер + подпись + поиск)
├── model/                       предметная область
│   ├── Describable.java         интерфейс текстового описания
│   ├── Oscillator.java          абстрактный базовый маятник
│   ├── MathematicalPendulum.java
│   ├── SpringPendulum.java
│   ├── PendulumType.java        enum типов маятников
│   └── OscillationResult.java   record результата измерения
├── service/                     сценарии и доменные сервисы
│   ├── PendulumFactory.java     фабрика маятников
│   ├── Experiment.java          эксперимент с набором измерений
│   ├── MeasurementJournal.java  журнал в памяти + синхронизация с хранилищем
│   ├── PeriodCalculationService.java  сценарий расчёта периода
│   └── JournalMenuService.java  подменю журнала измерений
├── repository/                  доступ к хранилищу
│   ├── ExperimentRepository.java      интерфейс хранилища
│   └── JsonExperimentRepository.java  JSON-реализация (Jackson)
├── io/
│   └── ConsoleIO.java           ввод/вывод и валидация пользовательских данных
├── demo/                        демонстрационные сценарии
│   ├── PolymorphismDemo.java    массив, полиморфизм, equals/hashCode, record
│   ├── SortingDemo.java         Comparable, Comparator, List, массивы
│   ├── ExperimentDemo.java      Experiment и его исключения
│   └── ExceptionDemo.java       обзор видов исключений
└── exception/                   собственные исключения
    ├── PendulumCreationException.java
    ├── ExperimentClosedException.java
    └── PersistenceException.java
```

## 4. Назначение классов

### Слой `app`

- **`Main`** — единственная точка входа. Создаёт `ConsoleIO`, открывает журнал
  (`JsonExperimentRepository` + `MeasurementJournal`), передаёт их в
  `ConsoleApplication` и запускает его. Бизнес-логики не содержит.
- **`ConsoleApplication`** — контроллер интерфейса: печатает заголовок и меню,
  читает номер пункта, находит `MenuOption` и вызывает нужный сценарий
  (расчёт, журнал, демонстрации). Возвращает `false` из `execute`, когда
  выбран выход. Перехватывает `NoSuchElementException` при завершении ввода.
- **`MenuOption`** — перечисление пунктов меню. Хранит номер и подпись,
  умеет искать пункт по номеру (`fromNumber`) и печатать всё меню (`menuText`).
  Благодаря этому меню и обработка выбора не расходятся.

### Слой `model`

- **`Describable`** — интерфейс с методом `describe()`. Его реализуют
  `Oscillator` и `OscillationResult`, поэтому описание можно выводить
  полиморфно через общий тип.
- **`Oscillator`** — абстрактный класс: хранит имя, объявляет
  `calculatePeriod()` и `getType()`, реализует `Comparable<Oscillator>`,
  `equals`, `hashCode`, `toString`, `describe()` и общую частоту
  `calculateFrequency()`. Также содержит защищённый метод `requirePositive`,
  который переиспользуют наследники.
- **`MathematicalPendulum`**, **`SpringPendulum`** — наследники с собственными
  полями и формулами периода. Валидируют параметры через `requirePositive`,
  переопределяют `equals`/`hashCode`/`toString` с учётом своих полей.
- **`PendulumType`** — enum: номер для меню, русское название, формула.
  `fromMenuNumber` превращает ввод пользователя в тип или бросает
  `IllegalArgumentException`.
- **`OscillationResult`** — неизменяемая запись с компактным конструктором,
  который проверяет все компоненты. Реализует `Comparable` и `Describable`,
  умеет создаваться из маятника (`of`) и считать частоту (`frequencyHz`).

### Слой `service`

- **`PendulumFactory`** — статическая фабрика. Метод `create(type, ...)`
  выбирает конкретный класс по `PendulumType` и оборачивает
  `IllegalArgumentException` в проверяемое `PendulumCreationException`.
  Есть удобные методы `mathematical` и `spring`.
- **`Experiment`** — доменная сущность: название, список результатов, флаг
  закрытия. Запрещает добавлять результаты в закрытый эксперимент
  (`ExperimentClosedException`) и дубликаты по имени
  (`IllegalArgumentException`), считает средний период и самый быстрый маятник.
- **`MeasurementJournal`** — хранит результаты в `ArrayList` и после каждого
  изменения вызывает `ExperimentRepository.save`. Если сохранение не удалось,
  последняя запись откатывается (`removeLast`), чтобы память и файл не
  расходились. Загрузка выполняется методом `load`.
- **`PeriodCalculationService`** — сценарий «посчитать период»: спрашивает тип,
  затем параметры, создаёт маятник фабрикой, печатает T и ν, сохраняет
  `OscillationResult` в журнал. Обрабатывает `PendulumCreationException`
  и `PersistenceException`.
- **`JournalMenuService`** — подменю журнала: показать, добавить тестовый
  результат, очистить, вернуться. Работает в цикле, пока пользователь не
  выберет «назад».

### Слой `repository`

- **`ExperimentRepository`** — абстракция хранилища (`load`, `save`).
- **`JsonExperimentRepository`** — реализация на Jackson:
  - читает `List<OscillationResult>` из JSON;
  - если файла нет, возвращает пустой список;
  - сохраняет через временный файл и атомарное перемещение
    (`ATOMIC_MOVE` с запасным вариантом), чтобы не потерять данные при сбое;
  - ошибки ввода-вывода оборачивает в `PersistenceException`.

### Слой `io`

- **`ConsoleIO`** — обёртка над `BufferedReader`/`PrintWriter` в UTF-8.
  Методы:
  - `readLine(prompt)` — строка или `NoSuchElementException` при EOF;
  - `readInt(prompt)` — цикл до корректного целого;
  - `readIntInRange(prompt, min, max)` — дополнительно проверяет диапазон;
  - `readPositiveDouble(prompt)` — принимает точку и запятую, отклоняет
    отрицательные, нулевые, `NaN` и бесконечные значения.
  Все сообщения об ошибках выводятся здесь, поэтому сценарии не дублируют
  разбор чисел.

### Слой `demo`

- **`PolymorphismDemo`** — массив `Oscillator[]` с объектами разных наследников,
  полиморфный вызов `calculatePeriod()`, проверка `equals`/`hashCode`,
  демонстрация проверки параметров и возможностей записи.
- **`SortingDemo`** — `ArrayList<Oscillator>` и `Collections.sort`,
  `Oscillator[]` и `Arrays.sort`, сортировка `OscillationResult` через
  `Comparable` и через `Comparator` в обратном порядке.
- **`ExperimentDemo`** — успешный эксперимент, закрытие, попытка добавить
  результат после закрытия, статистика пустого эксперимента, дубликат.
- **`ExceptionDemo`** — пять примеров: `NumberFormatException`,
  `IllegalArgumentException`, `PendulumCreationException`,
  `ExperimentClosedException`, неизвестный тип маятника.

### Слой `exception`

- **`PendulumCreationException`** — checked-исключение фабрики, хранит причину.
- **`ExperimentClosedException`** — unchecked, нарушение состояния эксперимента.
- **`PersistenceException`** — unchecked, ошибки чтения/записи JSON.

## 5. Как всё взаимодействует

```
Пользователь
    │
    ▼
ConsoleIO ◄────────────── ConsoleApplication ◄──── Main
    ▲                         │  ▲                 │
    │                         │  └── MenuOption     │ создаёт
    │                         ▼                     ▼
    │            PeriodCalculationService     MeasurementJournal
    │            JournalMenuService                  │
    │            Demo-классы                         ▼
    │                         │            JsonExperimentRepository
    │                         ▼                     │
    │                    PendulumFactory            ▼
    │                         │               data/measurements.json
    │                         ▼
    └──────────────────  Oscillator (abstract)
                              ├── MathematicalPendulum
                              └── SpringPendulum
```

### Запуск

1. `Main.main` создаёт `ConsoleIO(System.in, System.out)`.
2. Создаётся `JsonExperimentRepository` с путём `data/measurements.json`.
3. `MeasurementJournal.load()` восстанавливает сохранённые результаты.
   При ошибке выводится сообщение, программа продолжает работу с пустым журналом.
4. Создаётся `ConsoleApplication(io, journal)`, который внутри создаёт
   `PeriodCalculationService`, `JournalMenuService` и четыре demo-класса.
5. Запускается цикл меню.

### Расчёт периода (пункт 3)

1. `PeriodCalculationService.run()` печатает доступные типы.
2. `ConsoleIO.readInt` читает номер, `PendulumType.fromMenuNumber` возвращает тип
   (при ошибке сообщение и повторный ввод).
3. В зависимости от типа читаются `l`/`g` или `m`/`k` через
   `ConsoleIO.readPositiveDouble`.
4. `PendulumFactory.create` создаёт нужный наследник `Oscillator`.
5. `OscillationResult.of(oscillator)` вызывает полиморфный `calculatePeriod()`
   и создаёт запись.
6. Результат печатается и через `MeasurementJournal.add` сохраняется в JSON.
   При ошибке сохранения запись откатывается.

### Журнал (пункт 8)

`JournalMenuService` в цикле показывает подменю. Просмотр берёт
`journal.results()` (защищённая копия списка). Добавление создаёт тестовый
`SpringPendulum`, превращает его в `OscillationResult` и вызывает
`MeasurementJournal.add`. Очистка вызывает `journal.clear()`, который
сохраняет пустой список и очищает память. Возврат в главное меню завершает
цикл подменю.

### Демонстрации (пункты 4–7)

Каждый demo-класс получает только `ConsoleIO` и не зависит от журнала.
`ConsoleApplication` вызывает их методы `run()`. Внутри создаются объекты
модели, вызываются их полиморфные методы, а исключения перехватываются и
печатаются — программа продолжает работу.

## 6. Обработка ошибок и валидация

| Ситуация | Обработка |
|---|---|
| Введено не целое число | `ConsoleIO.readInt` печатает ошибку и просит повторить |
| Номер меню вне диапазона | `readIntInRange` / `MenuOption.fromNumber` |
| Введено не число или `l ≤ 0` | `ConsoleIO.readPositiveDouble` повторяет запрос |
| Неизвестный тип маятника | `PendulumType.fromMenuNumber` → `IllegalArgumentException` |
| Некорректные параметры модели | конструкторы → `IllegalArgumentException`, фабрика → `PendulumCreationException` |
| Добавление в закрытый эксперимент | `ExperimentClosedException` |
| Статистика пустого эксперимента | `IllegalStateException` |
| Ошибка JSON | `PersistenceException`, журнал откатывает последнюю запись |
| Конец ввода (EOF) | `NoSuchElementException` перехватывается в `ConsoleApplication` |

## 7. Формат хранения

`data/measurements.json` — массив объектов записи `OscillationResult`:

```json
[ {
  "type" : "MATHEMATICAL",
  "oscillatorName" : "Маятник на нити",
  "periodSeconds" : 2.0060666807106475
} ]
```

Запись сериализуется Jackson по компонентам: `type`, `oscillatorName`,
`periodSeconds`. При загрузке неизвестные поля игнорируются
(`FAIL_ON_UNKNOWN_PROPERTIES` отключён), что делает формат устойчивым
к расширению.

## 8. Сборка и запуск

Требования: JDK 26 (в `pom.xml` указан `maven.compiler.release=26`).

```bash
mvn clean compile
mvn exec:java
```

Альтернатива без Maven (классы уже собраны в `target/classes`):

```bash
java -cp "target/classes;<jackson-databind>;<jackson-core>;<jackson-annotations>" ru.urfu.student.pendulum.app.Main
```

Зависимость Jackson объявлена в `pom.xml` (`jackson-databind 2.23.1`).
Рабочая папка должна быть корнем проекта, чтобы путь `data/measurements.json`
указывал на существующий каталог (при отсутствии каталог создаётся сам).

## 9. Пример сеанса

```
Пункт меню > 3
Типы маятников: 1 - Математический маятник, 2 - Пружинный маятник
Номер типа маятника > 1
Длина нити l, м > 1
Ускорение свободного падения g, м/с^2 > 9.81
Период колебаний: 2,006 с
Частота колебаний: 0,498 Гц
Математический маятник «Маятник на нити»: T = 2,006 с, ν = 0,498 Гц (T = 2π·√(l / g))
Результат записан в журнал. Всего записей: 2.
```

При неверном вводе программа не завершается:

```
Пункт меню > abc
Ошибка: «abc» не является целым числом. Повторите ввод.
Пункт меню > 0
Некорректный ввод: пункта с номером 0 нет.
```

## 10. Архитектурные решения

- **Разделение на слои.** `app` знает только о сценариях, `service` — о модели
  и хранилище, `model` не зависит от ввода-вывода, `repository` скрывает JSON.
  Ни один класс не отвечает за программу целиком.
- **Единая ответственность.** `Main` собирает зависимости, `ConsoleApplication`
  управляет меню, `ConsoleIO` отвечает за ввод/вывод, каждый demo-класс — за
  одну тему, каждый сервис — за один сценарий.
- **Повторное использование.** Проверка положительных чисел — `requirePositive`
  в `Oscillator`; чтение и валидация ввода — `ConsoleIO`; вывод описаний —
  `describe()` через интерфейс `Describable`; сохранение — один
  `MeasurementJournal` для всех сценариев.
- **Параметризация.** `Oscillator[]` и `List<Oscillator>` обрабатываются
  общим циклом; `compareTo` и `Comparator` позволяют менять порядок без
  изменения классов; `MenuOption` хранит номер и подпись рядом.
- **Безопасность состояния.** Поля маятников и записи `OscillationResult`
  неизменяемы, доступ к изменяемому состоянию `Experiment` идёт только через
  методы, а `MeasurementJournal.results()` и `Experiment.results()` возвращают
  защищённую копию `List.copyOf`.
- **Именование и форматирование.** Классы — `UpperCamelCase`, методы и
  переменные — `lowerCamelCase`, константы — `UPPER_SNAKE_CASE`, пакеты —
  строчные. Отступы 4 пробела, фигурные скобки на той же строке, импорты
  сгруппированы.

## 11. Что изменилось по сравнению с исходной версией

- Монолитный `Main` (407 строк) разбит на `Main`, `ConsoleApplication`,
  `MenuOption`, два сервиса и четыре demo-класса.
- `InputReader` заменён на `ConsoleIO` с полноценной валидацией и повтором
  ввода (старый файл удалён).
- Геттеры `SpringPendulum.getM()/getK()` переименованы в
  `getMass()/getStiffness()`, `MathematicalPendulum.getG()` — в `getGravity()`.
- `Oscillator` реализует `Describable`, добавлен общий `calculateFrequency()`.
- В `PendulumFactory` добавлены типизированные методы `mathematical` и `spring`.
- Подменю журнала стало циклическим и использует проверку диапазона.
- Добавлены Javadoc-комментарии к классам и ключевым методам.
