package com.autbank.mockefinanceira.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPInputStream;

public class GzipUtil {

    public static String extrairLoteDescompactado(String xml) {
        try {
            // 1. Extrair conteúdo dentro da tag <lote>
            String loteBase64 = extrairTag(xml, "lote");

            if (loteBase64 == null || loteBase64.isEmpty()) {
                throw new RuntimeException("Tag <lote> não encontrada ou vazia.");
            }

            // 2. Base64 → bytes GZIP
            byte[] gzipBytes = Base64.getDecoder().decode(loteBase64);

            // 3. Descompactar GZIP
            try (ByteArrayInputStream bais = new ByteArrayInputStream(gzipBytes);
                 GZIPInputStream gzipIn = new GZIPInputStream(bais);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[8192];
                int len;
                while ((len = gzipIn.read(buffer)) != -1) {
                    baos.write(buffer, 0, len);
                }

                // 4. Retornar texto descompactado
                return baos.toString(StandardCharsets.UTF_8);
            }

        } catch (Exception e) {
            System.err.println("Erro ao extrair e descompactar <lote>: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static String extrairTag(String xml, String tag) {
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";

        int start = xml.indexOf(open);
        int end = xml.indexOf(close);

        if (start == -1 || end == -1) return null;

        start += open.length();
        return xml.substring(start, end).trim();
    }

}