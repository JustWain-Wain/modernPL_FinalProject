package ru.urfu.student.pendulum.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.urfu.student.pendulum.exception.PersistenceException;
import ru.urfu.student.pendulum.model.OscillationResult;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

public final class JsonExperimentRepository implements ExperimentRepository {
    private static final TypeReference<List<OscillationResult>> RESULTS_TYPE = new TypeReference<>() {};

    private final Path file;
    private final ObjectMapper mapper;

    public JsonExperimentRepository(Path file) {
        this(file, createMapper());
    }

    public JsonExperimentRepository(Path file, ObjectMapper mapper) {
        this.file = Objects.requireNonNull(file, "Путь к файлу хранилища не может быть null.");
        this.mapper = Objects.requireNonNull(mapper, "ObjectMapper не может быть null.");
    }

    public Path getFile() {
        return file;
    }

    @Override
    public List<OscillationResult> load() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<OscillationResult> results = mapper.readValue(file.toFile(), RESULTS_TYPE);
            return results == null ? List.of() : results;
        } catch (IOException e) {
            throw new PersistenceException(
                    "Не удалось прочитать журнал измерений из файла " + absolutePath() + ": "
                            + e.getMessage(), e);
        }
    }

    @Override
    public void save(List<OscillationResult> results) {
        Objects.requireNonNull(results, "Коллекция результатов не может быть null.");

        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        Path temp = absoluteFile.resolveSibling(absoluteFile.getFileName() + ".tmp");
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), results);
            moveAtomically(temp, absoluteFile);
        } catch (IOException e) {
            deleteQuietly(temp);
            throw new PersistenceException(
                    "Не удалось сохранить журнал измерений в файл " + absolutePath() + ": "
                            + e.getMessage(), e);
        }
    }

    private static void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {}
    }

    private String absolutePath() {
        return file.toAbsolutePath().toString();
    }

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }
}
