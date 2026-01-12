package com.autbank.mockefinanceira.util;

import com.autbank.mockefinanceira.config.TrustStoreLoader;
import org.springframework.stereotype.Component;

import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

@Component
public class ClientCertificateValidator {

    private final TrustStoreLoader trustStoreLoader;

    public ClientCertificateValidator(TrustStoreLoader trustStoreLoader) {
        this.trustStoreLoader = trustStoreLoader;
    }


    private void validarContraCadeia(X509Certificate clientCert) {

        try {
            KeyStore ts = trustStoreLoader.getTrustStore();
            var aliases = ts.aliases();

            boolean valido = false;

            while (aliases.hasMoreElements()) {
                String alias = aliases.nextElement();
                Certificate ca = ts.getCertificate(alias);

                try {
                    clientCert.verify(ca.getPublicKey());
                    valido = true;
                    break;
                } catch (Exception ignored) {
                    // não bateu, tenta o próximo
                }
            }

            if (!valido) {
                throw new RuntimeException("Certificado do cliente não pertence à cadeia confiável.");
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao validar cadeia: " + e.getMessage());
        }
    }
}
