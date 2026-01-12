package com.autbank.mockefinanceira.service;

import com.autbank.mockefinanceira.db.FileDatabaseLoteAssincrono;
import com.autbank.mockefinanceira.util.CertificateUtils;
import com.autbank.mockefinanceira.util.Schemas;
import com.autbank.mockefinanceira.util.XmlContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.Random;

@Service
public class PublicarLoteService {

    private static final Logger logger = LoggerFactory.getLogger(PublicarLoteService.class);
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static class ErrorXmlHandler implements ErrorHandler {
        @Override
        public void warning(SAXParseException exception) throws SAXException {
            logger.error("Warning: " + exception.getMessage());
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            logger.error("Error: " + exception.getMessage());
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            logger.error("Fatal error: " + exception.getMessage());
            throw exception;
        }
    }

    public static String generateRandomID() {
        Random random = new Random();
        StringBuilder idBuilder = new StringBuilder("ID");
        for (int i = 0; i < 20; i++) {
            int digit = random.nextInt(10);
            idBuilder.append(digit);
        }
        return idBuilder.toString();
    }



    public static String processarLoteCripto(String xml) throws Exception {
        Document documentReceived = parserBodyXml(xml);
        String thumbprint = documentReceived.getElementsByTagName(XmlContent.TAG_ID_CERTIFICADO).item(0).getTextContent();
        String encryptedKeyBase64 = documentReceived.getElementsByTagName(XmlContent.TAG_CHAVE).item(0).getTextContent();
        String encryptedDataBase64 = documentReceived.getElementsByTagName(XmlContent.TAG_LOTE).item(0).getTextContent();

        PrivateKey privateKey = CertificateUtils.loadPrivateKey(CertificateUtils.FILE_PRIVATE_KEY_CRIPTO);
        String nbProtocol = generateNumberProtocol();
        storeDatabaseInMemory(encryptedKeyBase64, xml, privateKey, nbProtocol);
        String id = generateRandomID();
        Document docResponse = createXmlResponse(id, nbProtocol);
        PrivateKey privateKeyAssign = CertificateUtils.loadPrivateKey(PublicarLoteService.class.getClassLoader().getResource(CertificateUtils.FILE_PRIVATE_KEY_SIGN));
        String xmlResponseAssigned = CertificateUtils.signXML(docResponse, privateKeyAssign, id);
        XmlContent.validateXmlResponse(xmlResponseAssigned, Schemas.SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO);
        return xmlResponseAssigned;
    }

    private static String generateNumberProtocol() {
        int maxLength = 19;
        String yearMonth = new SimpleDateFormat("yyyyMM").format(new Date());
        long randomNumber = (long) (Math.random() * Math.pow(10, maxLength));
        return String.format("%d.%s.%s", 4, yearMonth, String.format("%0" + maxLength + "d", randomNumber));
    }

    
    public static Document parserBodyXml(String xml) throws SAXException, URISyntaxException, ParserConfigurationException, IOException {
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        URL resourceUrl = PublicarLoteService.class.getClassLoader().getResource("schemas/" + Schemas.SCHEMA_ENVIA_LOTE_CRIPTO);
        Schema schema = schemaFactory.newSchema(Paths.get(resourceUrl.toURI()).toFile());
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true); //validar XSD
        dbf.setSchema(schema);

        DocumentBuilder db = dbf.newDocumentBuilder();
        db.setErrorHandler(new ErrorXmlHandler());
        return db.parse(new InputSource(new StringReader(xml)));

    }


    public static Document createXmlResponse(String id, String nbProtocol) throws TransformerException, ParserConfigurationException{

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document docResponse = dBuilder.newDocument();
        Element eFinanceira = docResponse.createElementNS(XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO, XmlContent.TAG_EFINANCEIRA);
        eFinanceira.setAttribute("xmlns", XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO);
        eFinanceira.setAttribute("xmlns:ds", "http://www.w3.org/2000/09/xmldsig#");
        eFinanceira.setAttribute("xmlns:xs", "http://www.w3.org/2001/XMLSchema");

        docResponse.appendChild(eFinanceira);

        Element retornoLoteEventosAssincrono = docResponse.createElementNS(XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO, XmlContent.TAG_RETORNO_LOTE_EVENTOS_ASSINCRONO);
        retornoLoteEventosAssincrono.setAttribute(XmlContent.TAG_ID, id);
        eFinanceira.appendChild(retornoLoteEventosAssincrono);

        Element cnpjDeclarante = docResponse.createElement(XmlContent.TAG_CNPJ_DECLARANTE);
        cnpjDeclarante.setTextContent(XmlContent.CNPJ_DECLARANTE);
        retornoLoteEventosAssincrono.appendChild(cnpjDeclarante);

        Element status = docResponse.createElement(XmlContent.TAG_STATUS);
        retornoLoteEventosAssincrono.appendChild(status);

        Element cdResposta = docResponse.createElement(XmlContent.TAG_CD_RESPOSTA);
        cdResposta.setTextContent(XmlContent.CDRESPOSTA_LOTE_EM_PROCESSAMENTO);
        status.appendChild(cdResposta);

        Element descResposta = docResponse.createElement(XmlContent.TAG_DESC_RESPOSTA);
        descResposta.setTextContent("O lote está em processamento pela eFinanceira");
        status.appendChild(descResposta);

        Element dadosRecepcaoLote = docResponse.createElement(XmlContent.TAG_DADOS_RECEPCAO_LOTE);
        retornoLoteEventosAssincrono.appendChild(dadosRecepcaoLote);

        LocalDateTime now = LocalDateTime.now();
        Element dhRecepcao = docResponse.createElement(XmlContent.TAG_DH_RECEPCAO);
        dhRecepcao.setTextContent(now.format(FORMATTER));
        dadosRecepcaoLote.appendChild(dhRecepcao);

        Element versaoAplicativoRecepcao = docResponse.createElement(XmlContent.TAG_VERSAO_APLICATIVO_RECEPCAO);
        versaoAplicativoRecepcao.setTextContent(XmlContent.VERSAO);
        dadosRecepcaoLote.appendChild(versaoAplicativoRecepcao);

        Element protocoloEnvio = docResponse.createElement(XmlContent.TAG_PROTOCOLO_ENVIO);
        protocoloEnvio.setTextContent(nbProtocol);
        dadosRecepcaoLote.appendChild(protocoloEnvio);

        return docResponse;
    }

    public static void storeDatabaseInMemory(
            String encryptedKeyBase64,
            String encryptedDataBase64,
            PrivateKey privateKey,
            String nbProtocol) throws Exception {


        String message = descriptografarLote(encryptedDataBase64, privateKey);


        // Salva no arquivo
        FileDatabaseLoteAssincrono.save(nbProtocol, message);
    }



    /****************************************************************************************************************************/




        // Constantes baseadas na sua implementação original (AES 128)
        private static final int TAMANHO_CHAVE_AES = 16;
        private static final int TAMANHO_IV = 16;

        /**
         * Descriptografa o XML do lote da e-Financeira.
         * * @param xmlCriptografado String contendo o XML completo (<eFinanceira>...<loteCriptografado>...)
         * @param privateKey A chave privada RSA correspondente ao certificado público usado na encriptação.
         * @return O XML original (conteúdo do lote) em formato String.
         */
        public static String descriptografarLote(String xmlCriptografado, PrivateKey privateKey) throws Exception {

            // 1. Ler o XML e extrair o conteúdo Base64 das tags <chave> e <lote>
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            dbFactory.setNamespaceAware(true); // Importante para XMLs com namespaces
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            InputStream is = new ByteArrayInputStream(xmlCriptografado.getBytes("UTF-8"));
            Document doc = dBuilder.parse(is);

            String chaveB64 = getTagValue("chave", doc.getDocumentElement());
            String loteB64 = getTagValue("lote", doc.getDocumentElement());

            if (chaveB64 == null || loteB64 == null) {
                throw new Exception("XML inválido: tags <chave> ou <lote> não encontradas.");
            }

            // 2. Decodificar Base64
            byte[] chaveEncryptedBlob = Base64.getDecoder().decode(chaveB64);
            byte[] loteEncrypted = Base64.getDecoder().decode(loteB64);

            // 3. Descriptografar a chave AES + IV usando a PrivateKey (RSA) recebida
            byte[] keyAndIvDecrypted = descriptografarChaveAssimetrica(chaveEncryptedBlob, privateKey);

            if (keyAndIvDecrypted == null || keyAndIvDecrypted.length < (TAMANHO_CHAVE_AES + TAMANHO_IV)) {
                throw new Exception("Falha ao descriptografar a chave simétrica. Verifique se a PrivateKey está correta.");
            }

            // 4. Separar a Chave AES e o IV do array resultante
            // O código original concatenou: [SECRET] + [IV]
            byte[] secret = Arrays.copyOfRange(keyAndIvDecrypted, 0, TAMANHO_CHAVE_AES);
            byte[] iv = Arrays.copyOfRange(keyAndIvDecrypted, TAMANHO_CHAVE_AES, TAMANHO_CHAVE_AES + TAMANHO_IV);

            // 5. Descriptografar o conteúdo (Lote) usando AES
            byte[] xmlDescriptografadoBytes = descriptografarChaveSimetrica(loteEncrypted, secret, iv);

            // 6. Converter bytes de volta para String
            // Nota: Se o código de encriptação passar a usar GZIP real no futuro,
            // aqui você precisará adicionar um GZIPInputStream antes de converter para String.
            return new String(xmlDescriptografadoBytes, "UTF-8");
        }

         static byte[] descriptografarChaveAssimetrica(byte[] dadosCriptografados, PrivateKey privateKey) {
            try {
                Cipher cipher = Cipher.getInstance("RSA");
                cipher.init(Cipher.DECRYPT_MODE, privateKey);
                return cipher.doFinal(dadosCriptografados);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

    static byte[] descriptografarChaveSimetrica(byte[] mensagemCriptografada, byte[] secret, byte[] iv) {
            try {
                SecretKeySpec secretKeySpec = new SecretKeySpec(secret, "AES");
                IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);

                // O modo deve bater com o original: AES/CBC/PKCS5Padding
                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);

                return cipher.doFinal(mensagemCriptografada);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        // Auxiliar para pegar valor da tag XML
        static String getTagValue(String tag, Element element) {
            NodeList nodeList = element.getElementsByTagName(tag);
            if (nodeList != null && nodeList.getLength() > 0) {
                NodeList childNodes = nodeList.item(0).getChildNodes();
                if (childNodes.getLength() > 0) {
                    return childNodes.item(0).getNodeValue();
                }
            }
            return null;
        }

   
}

