package com.autbank.mockefinanceira.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

public class FileDatabaseEvento {

    private static final Path FILE_PATH = Path.of("src/main/resources/db/evento.txt");

    static {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            if (!Files.exists(FILE_PATH)) {
                Files.createFile(FILE_PATH);
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro criando arquivo DB", e);
        }
    }

    public static synchronized void save(String id, String evento, String chave, String nrRecibo, String status) throws IOException {
        String sanitizedEvento = sanitize(evento);
        String sanitizedChave = sanitize(chave);
        String sanitizedNrRecibo = sanitize(nrRecibo);
        String sanitizedStatus = sanitize(status);

        String line = String.join("|",
                id,
                sanitizedEvento,
                sanitizedChave,
                sanitizedNrRecibo,
                sanitizedStatus
        );

        Files.writeString(FILE_PATH, line + System.lineSeparator(), StandardOpenOption.APPEND);
    }

    private static String sanitize(String value) {
        if (value == null) return "";
        return value.replace("\n", " ").replace("\r", " ");
    }

    public static synchronized Optional<String> findById(String id) throws IOException {
        return Files.lines(FILE_PATH)
                .filter(l -> l.startsWith(id + "|"))
                .map(l -> l.substring(l.indexOf("|") + 1))
                .findFirst();
    }

    public static synchronized Optional<String[]> findEventoAtivoPorChaveEEvento(String evento, String chave) throws IOException {
        return Files.lines(FILE_PATH)
                .map(l -> l.split("\\|"))
                .filter(parts -> parts.length >= 5)
                .filter(parts -> parts[1].equals(evento))   // EVENTO
                .filter(parts -> parts[2].equals(chave))    // CHAVE
                .filter(parts -> parts[4].equals("ATIVO"))  // STATUS
                .findFirst();
    }

    public static synchronized Optional<String[]> findEventoAtivo(String evento) throws IOException {
        return Files.lines(FILE_PATH)
                .map(l -> l.split("\\|"))
                .filter(parts -> parts.length >= 5)
                .filter(parts -> parts[1].equals(evento))   // EVENTO
                .filter(parts -> parts[4].equals("ATIVO"))  // STATUS
                .findFirst();
    }

    public static synchronized Optional<String[]> findEventoAtivoPorChave(String chave, String evento) throws IOException {
        return Files.lines(FILE_PATH)
                .map(l -> l.split("\\|"))
                .filter(parts -> parts.length >= 5)
                .filter(parts -> parts[2].equals(chave))   // CHAVE
                .filter(parts -> parts[1].equals(evento))  // EVENTO
                .filter(parts -> parts[4].equals("ATIVO")) // STATUS
                .findFirst();
    }

    public static synchronized Optional<String[]> findEventoAtivoPorChavePrefixo(String chavePrefixo, String evento) throws IOException {
        return Files.lines(FILE_PATH)
                .map(l -> l.split("\\|"))
                .filter(parts -> parts.length >= 5)
                .filter(parts -> parts[2].startsWith(chavePrefixo)) // CHAVE LIKE prefix%
                .filter(parts -> parts[1].equals(evento))           // EVENTO
                .filter(parts -> parts[4].equals("ATIVO"))          // STATUS
                .findFirst();
    }

    public static synchronized Optional<String[]> findEventoPorIdEEvento(String id, String evento) throws IOException {
        return Files.lines(FILE_PATH)
                .map(l -> l.split("\\|"))
                .filter(parts -> parts.length >= 5)
                .filter(parts -> parts[0].equals(id))      // ID
                .filter(parts -> parts[1].equals(evento))  // EVENTO
                .findFirst();
    }


}
