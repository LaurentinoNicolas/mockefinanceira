package com.autbank.mockefinanceira.util;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.crypto.*;
import javax.xml.crypto.dsig.*;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

public class CertificateUtils {

    public static void validarCertificado(HttpServletRequest request) {
        X509Certificate[] certs =
                (X509Certificate[]) request.getAttribute("jakarta.servlet.request.X509Certificate");

        if (certs == null || certs.length == 0) {
            throw new RuntimeException("Nenhum certificado de cliente encontrado na requisição.");
        }

        X509Certificate clientCert = certs[0];

        try {
            clientCert.checkValidity();
        } catch (Exception e) {
            throw new RuntimeException("Certificado expirado ou inválido.");
        }

    }


    private static final Logger logger = LoggerFactory.getLogger(CertificateUtils.class);

    public static final String FILE_PRIVATE_KEY_SIGN = "certs/private_sign.key";
    public static final String FILE_PRIVATE_KEY_CRIPTO = Path.of("src/main/resources/certs/keystore-teste.jks").toString();
    public static final String FILE_CERTIFICATE_SIGN = "certs/certificate_sign.crt";
    public static final String SIGN_METHOD = "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";

    public static X509Certificate loadCertificate(URI filePathUri) throws CertificateException, FileNotFoundException, IOException {
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        try (FileInputStream fis = new FileInputStream(new File(filePathUri))) {
            return (X509Certificate) certFactory.generateCertificate(fis);
        }
    }

    public static PrivateKey loadPrivateKey(URL privateKeyUrl) {
        byte[] keyBytes;
        try {
            keyBytes = Files.readAllBytes(Paths.get(privateKeyUrl.toURI()));

            String privateKeyPEM = new String(keyBytes)
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] decoded = Base64.getDecoder().decode(privateKeyPEM);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePrivate(spec);
        } catch (IOException | URISyntaxException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            logger.error(e.getMessage());
        }
        return null;
    }

    public static PrivateKey loadPrivateKey(String privateKeyUrl) {
        byte[] keyBytes;
        try {
            // CARREGAR A CHAVE PRIVADA DO KEYSTORE DE TESTE
            KeyStore ks = KeyStore.getInstance("JKS");
            // Use o KeyStore e as senhas que você definiu no Keytool
            ks.load(new FileInputStream(privateKeyUrl), "123456".toCharArray());

            // Use o alias que você definiu no Keytool
            PrivateKey privateKey = (PrivateKey) ks.getKey("meuTesteRFB", "123456".toCharArray());
            return privateKey;
        } catch (IOException | UnrecoverableKeyException | NoSuchAlgorithmException | CertificateException |
                 KeyStoreException e) {
            logger.error(e.getMessage());
        }
        return null;
    }

    public static byte[] decryptAESKeyWithRSA(byte[] encryptedKey, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(encryptedKey);
    }



    public static byte[] decryptDataWithAES(byte[] encryptedData, byte[] aesKey) throws Exception {
        byte[] iv = Arrays.copyOfRange(encryptedData, 0, 16);
        byte[] actualEncryptedData = Arrays.copyOfRange(encryptedData, 16, encryptedData.length);

        SecretKeySpec secretKeySpec = new SecretKeySpec(aesKey, "AES");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, new IvParameterSpec(iv));
        return cipher.doFinal(actualEncryptedData);
    }

    public static String decrypted(String encryptedKeyBase64, String encryptedDataBase64, PrivateKey privateKey) throws Exception {
        byte[] encryptedKey = Base64.getDecoder().decode(encryptedKeyBase64);
        byte[] decryptedKey = CertificateUtils.decryptAESKeyWithRSA(encryptedKey, privateKey);

        byte[] encryptedData = Base64.getDecoder().decode(encryptedDataBase64);
        byte[] decryptedData = CertificateUtils.decryptDataWithAES(encryptedData, decryptedKey);

        return new String(decryptedData, XmlContent.ENCODING);
    }




    private static class CustomURIDereferencer implements URIDereferencer {
        private final Document document;

        public CustomURIDereferencer(Document document) {
            this.document = document;
        }

        @Override
        public Data dereference(URIReference uriReference, XMLCryptoContext context) throws URIReferenceException {
            String uri = uriReference.getURI();

            if (uri.startsWith("#")) {
                String id = uri.substring(1);
                Element element = findElementById(document, id);

                if (element != null) {
                    return new NodeSetData() {
                        @Override
                        public Iterator<Node> iterator() {
                            // Retorna apenas o elemento do ID referenciado
                            return Collections.singleton((Node) element).iterator();
                        }
                    };
                } else {
                    throw new URIReferenceException("Cannot resolve element with ID " + id);
                }
            } else {
                throw new URIReferenceException("Unsupported URI: " + uri);
            }
        }


        private Element findElementById(Document document, String id) {
            NodeList nodeList = document.getElementsByTagName("*");
            // Loop original:
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                if (id.equals(element.getAttribute("id"))) {
                    return element;
                }
            }
            return null;
        }
    }

    public static String signXML(Document document, PrivateKey privateKey, String id) {
        URL resourceUrl = CertificateUtils.class.getClassLoader().getResource(FILE_CERTIFICATE_SIGN);
        X509Certificate cert;
        try {
            cert = loadCertificate(resourceUrl.toURI());
            XMLSignatureFactory factory = XMLSignatureFactory.getInstance("DOM");
            Transform envelopedTransform = factory.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null);
            Transform canonicalizationTransform = factory.newTransform(CanonicalizationMethod.INCLUSIVE, (C14NMethodParameterSpec) null);
            List<Transform> transforms = Arrays.asList(envelopedTransform, canonicalizationTransform);

            Reference ref = factory.newReference(
                    "#"+ id,
                    factory.newDigestMethod(DigestMethod.SHA256, null),
                    transforms,
                    null,
                    null
            );
            SignedInfo signedInfo = factory.newSignedInfo(
                    factory.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE, (C14NMethodParameterSpec) null),
                    factory.newSignatureMethod(SIGN_METHOD, null),
                    Collections.singletonList(ref)
            );

            KeyInfoFactory keyInfoFactory = factory.getKeyInfoFactory();
            X509Data x509Data = keyInfoFactory.newX509Data(Collections.singletonList(cert));
            KeyInfo keyInfo = keyInfoFactory.newKeyInfo(Collections.singletonList(x509Data));

            XMLSignature signature = factory.newXMLSignature(signedInfo, keyInfo);
            DOMSignContext signContext = new DOMSignContext(privateKey, document.getDocumentElement());
            signContext.setURIDereferencer(new CustomURIDereferencer(document));
            signature.sign(signContext);
            return XmlContent.documentToString(document);

        } catch (CertificateException | IOException | URISyntaxException | NoSuchAlgorithmException |
                 InvalidAlgorithmParameterException | MarshalException | XMLSignatureException e) {
            logger.error(e.getMessage());
        }

        return null;
    }


    public static String descriptografarLote(String xmlCriptografado, PrivateKey privateKey) throws Exception {

        // 1. Extrair campos do XML
        String chaveB64 = getValor(xmlCriptografado, "chave");
        String loteB64  = getValor(xmlCriptografado, "lote");

        byte[] chaveCripto = Base64.getDecoder().decode(chaveB64);
        byte[] loteCripto  = Base64.getDecoder().decode(loteB64);

        // 2. Decriptar chave AES + IV usando RSA
        byte[] chaveEIV = decryptRSA(chaveCripto, privateKey);

        // No envio você fez:
        // secret (16 bytes) + iv (16 bytes)
        byte[] aesKey = Arrays.copyOfRange(chaveEIV, 0, 16);
        byte[] iv     = Arrays.copyOfRange(chaveEIV, 16, 32);

        // 3. Decriptar o conteúdo com AES/CBC/PKCS5Padding
        byte[] xmlBytes = decryptAES(loteCripto, aesKey, iv);

        // 4. Se tivesse GZIP, aqui descompactaria.
        // MAS seu envio NÃO aplicou gzip → então apenas retornar texto.
        return new String(xmlBytes, StandardCharsets.UTF_8);
    }

    private static String getValor(String xml, String tag) {
        return xml.substring(xml.indexOf("<" + tag + ">") + tag.length() + 2,
                xml.indexOf("</" + tag + ">"));
    }

    private static byte[] decryptRSA(byte[] data, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        return cipher.doFinal(data);
    }

    private static byte[] decryptAES(byte[] encrypted, byte[] secret, byte[] iv) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(secret, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
        return cipher.doFinal(encrypted);
    }


}
