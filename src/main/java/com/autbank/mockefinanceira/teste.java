package com.autbank.mockefinanceira;

import com.autbank.mockefinanceira.service.PublicarLoteService;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.PrivateKey;

public class teste {

static String  XML = "C:/arquivosFN/transmissao/ID00000000052_59787242000110_202401_202406_08_08_2024_10h50m44s_evtMovOpFin_Signed_2025_12_11_12h40m50s.xml";
    public static void main(String[] args) throws Exception {

        try {
            testarDescriptografia(lerXmlComoString(XML));
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public static String lerXmlComoString(String caminhoArquivo) throws IOException {
        return new String(Files.readAllBytes(Paths.get(caminhoArquivo)), StandardCharsets.UTF_8);
    }

    public static void testarDescriptografia(String xmlCriptografado) throws Exception {

        // CARREGAR A CHAVE PRIVADA DO KEYSTORE DE TESTE
        KeyStore ks = KeyStore.getInstance("JKS");
        // Use o KeyStore e as senhas que você definiu no Keytool
        ks.load(new FileInputStream("C:\\arquivosFN\\certificado\\keystore-teste.jks"), "123456".toCharArray());

        // Use o alias que você definiu no Keytool
        PrivateKey privateKey = (PrivateKey) ks.getKey("meuTesteRFB", "123456".toCharArray());


        String xmlOriginal = PublicarLoteService.descriptografarLote(xmlCriptografado, privateKey);

        System.out.println("XML DESCRIPTOGRAFADO COM SUCESSO:\n" + xmlOriginal);
    }
}
