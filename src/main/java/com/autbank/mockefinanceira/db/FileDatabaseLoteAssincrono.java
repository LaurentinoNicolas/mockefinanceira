package com.autbank.mockefinanceira.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

public class FileDatabaseLoteAssincrono {

    private static final Path FILE_PATH = Path.of("src/main/resources/db/lote_assincrono.txt");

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

    public static synchronized void save(String protocolo, String conteudoXML) throws IOException {
        String caminhoXMLSalvo = salvarXml(conteudoXML, protocolo);
        String line = protocolo + "|" + caminhoXMLSalvo;
        Files.writeString(FILE_PATH, line + System.lineSeparator(), StandardOpenOption.APPEND);

    }

    public static synchronized Optional<String> findById(String id) throws IOException {
        return Files.lines(FILE_PATH)
                .filter(l -> l.startsWith(id + "|"))
                .map(l -> l.substring(l.indexOf("|") + 1))
                .findFirst();
    }

    private static String salvarXml(String conteudoXml, String nroProtocolo) throws IOException {

        String pasta = "C:/xmlRecebidosMockEfinanceira";
        Files.createDirectories(Paths.get(pasta));


        String horario = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy_MM_dd-HH_mm"));


        String nomeArquivo = nroProtocolo + "_" + horario + ".xml";


        Path caminho = Paths.get(pasta, nomeArquivo);

        Files.write(caminho, conteudoXml.getBytes(StandardCharsets.UTF_8));

        return caminho.toAbsolutePath().toString();
    }

    public static String xmlToString(String caminhoArquivo) throws IOException {
        return Files.readString(Paths.get(caminhoArquivo), StandardCharsets.UTF_8);
    }

}
