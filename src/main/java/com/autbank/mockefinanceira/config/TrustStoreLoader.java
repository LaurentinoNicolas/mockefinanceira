package com.autbank.mockefinanceira.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Enumeration;

@Component
public class TrustStoreLoader {

    @Value("${server.ssl.trust-store}")
    private String trustStorePath;

    @Value("${server.ssl.trust-store-password}")
    private String trustStorePassword;

    @Value("${server.ssl.trust-store-type}")
    private String trustStoreType;

    private KeyStore trustStore;

    // Carrega o truststore na inicialização
    @jakarta.annotation.PostConstruct
    public void init() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(removeClasspath(trustStorePath))) {

            trustStore = KeyStore.getInstance(trustStoreType);
            trustStore.load(is, trustStorePassword.toCharArray());

            System.out.println("===== TrustStore carregado com sucesso =====");
            listarCadeia();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar truststore: " + e.getMessage(), e);
        }
    }

    private String removeClasspath(String path) {
        return path.replace("classpath:", "");
    }

    public void listarCadeia() {
        try {
            Enumeration<String> aliases = trustStore.aliases();

            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate cert = trustStore.getCertificate(alias);

                if (cert instanceof X509Certificate x509) {
                    System.out.println("\nAlias: " + alias);
                    System.out.println("Emitido por: " + x509.getIssuerX500Principal());
                    System.out.println("Assunto: " + x509.getSubjectX500Principal());
                    System.out.println("Válido de: " + x509.getNotBefore());
                    System.out.println("Válido até: " + x509.getNotAfter());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível listar certificados: " + e.getMessage());
        }
    }

    public KeyStore getTrustStore() {
        return trustStore;
    }
}

