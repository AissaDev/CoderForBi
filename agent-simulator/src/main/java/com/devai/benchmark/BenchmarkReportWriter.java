package com.devai.benchmark;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Path;
/** Écrit le rapport d'exécution au format JSON. */
public final class BenchmarkReportWriter {
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    /** Écrit un rapport complet dans le fichier demandé. */
    public void write(BenchmarkRunReportDTO report, Path destination) {
        try { mapper.writeValue(destination.toFile(), report); }
        catch (IOException exception) { throw new IllegalStateException("Écriture du rapport impossible", exception); }
    }
}
