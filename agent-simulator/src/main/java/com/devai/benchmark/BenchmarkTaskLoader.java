package com.devai.benchmark;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
/** Charge les tâches JSON du benchmark. */
public final class BenchmarkTaskLoader {
    private final ObjectMapper objectMapper = new ObjectMapper();
    /** Lit une tâche depuis un fichier JSON. */
    public BenchmarkTaskDTO load(Path path) {
        try { return objectMapper.readValue(path.toFile(), BenchmarkTaskDTO.class); }
        catch (IOException exception) { throw new IllegalArgumentException("Tâche JSON illisible : " + path, exception); }
    }
}
