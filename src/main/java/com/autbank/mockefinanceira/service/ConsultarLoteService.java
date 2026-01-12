package com.autbank.mockefinanceira.service;

import com.autbank.mockefinanceira.db.FileDatabaseLoteAssincrono;
import com.autbank.mockefinanceira.exception.EFMockNotFoundException;
import com.autbank.mockefinanceira.util.CertificateUtils;
import com.autbank.mockefinanceira.util.ResponseUtil;
import com.autbank.mockefinanceira.util.Schemas;
import com.autbank.mockefinanceira.util.XmlContent;
import com.autbank.mockefinanceira.validate.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.Random;

@Service
public class ConsultarLoteService {


    public  String buscarRetorno(String numeroProtocolo) {
        return "teste realizado com sucesso: " + numeroProtocolo;
    }

    private static final Logger logger = LoggerFactory.getLogger(ConsultarLoteService.class);
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    static HashMap<String, IValidacao> registrosValidacao = new HashMap<String, IValidacao>();
    static {
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_CADASTRO_DECLARANTE, new ValidacaoCadDeclarante());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS, new ValidacaoMovOpFin());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_ABERTURA_EFINANCEIRA, new ValidacaoAberturaFin());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_CADASTRO_INTERMEDIARIO, new ValidacaoCadIntermediario());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_CADASTRO_PATROCINADO, new ValidacaoCadPatrocinado());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_FECHAMENTO_EFINANCEIRA, new ValidacaoFechamentoFin());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_EXCLUSAO, new ValidacaoExclusao());
        registrosValidacao.put(Schemas.NAMESPACE_EVENTO_EXCLUSAO_EFINANCEIRA, new ValidacaoExclusaoEfinanceira());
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

    /*public static String consultarLoteAssincrono(String nbProtocol) throws SQLException, EFMockNotFoundException {

        try(Connection connection = DatabaseInitializer.getDataSource().getConnection();
            PreparedStatement ps = connection.prepareStatement("SELECT * FROM  LOTE_ASSINCRONO WHERE ID = ?")){
            ps.setString(1, nbProtocol);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String id = generateRandomID();
                Document docResponse = createXmlProcessResponse(createXmlBasicResponse(id, XmlContent.CDRESPOSTA_LOTE_PROCESSADO_SUCESSO, XmlContent.CDRESPOSTA_LOTE_PROCESSADO_SUCESSO_DESC));
                docResponse = readProcessXml(rs.getString(2), docResponse);
                PrivateKey privateKeyAssign = CertificateUtils.loadPrivateKey(ConsultarLoteService.class.getClassLoader().getResource(CertificateUtils.FILE_PRIVATE_KEY_SIGN));
                String xmlResponseAssigned = CertificateUtils.signXML(docResponse, privateKeyAssign, id);
                XmlContent.validateXmlResponse(xmlResponseAssigned, Schemas.SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO);
                return xmlResponseAssigned;
            }else {
                String id = generateRandomID();
                Document docResponse = createXmlBasicResponse(id,  XmlContent.CDRESPOSTA_LOTE_NAO_ENCONTRADO, XmlContent.CDRESPOSTA_LOTE_NAO_ENCONTRADO_DESC);
                PrivateKey privateKeyAssign = CertificateUtils.loadPrivateKey(ConsultarLoteService.class.getClassLoader().getResource(CertificateUtils.FILE_PRIVATE_KEY_SIGN));
                String xmlResponseAssigned = CertificateUtils.signXML(docResponse, privateKeyAssign, id);
                String xmlResponse = XmlContent.documentToString(docResponse);
                XmlContent.validateXmlResponse(xmlResponseAssigned, Schemas.SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO);

                throw new EFMockNotFoundException(xmlResponse);
            }

        }
    }*/

    public static String consultarLoteAssincrono(String nbProtocol)
            throws EFMockNotFoundException, IOException {

        // Busca o XML no arquivo
        Optional<String> xmlEncontrado = FileDatabaseLoteAssincrono.findById(nbProtocol);

        if (xmlEncontrado.isPresent()) {

            String conteudoXml = FileDatabaseLoteAssincrono.xmlToString(xmlEncontrado.get());

            String id = generateRandomID();

            // Monta resposta de sucesso
            Document docResponse = createXmlProcessResponse(
                    createXmlBasicResponse(id,
                            XmlContent.CDRESPOSTA_LOTE_PROCESSADO_SUCESSO,
                            XmlContent.CDRESPOSTA_LOTE_PROCESSADO_SUCESSO_DESC)
            );

            // Aplica o XML processado dentro do <processamento>
            docResponse = readProcessXml(conteudoXml, docResponse);

            // Assina
            PrivateKey privateKeyAssign = CertificateUtils.loadPrivateKey(
                    ConsultarLoteService.class.getClassLoader().getResource(
                            CertificateUtils.FILE_PRIVATE_KEY_SIGN
                    )
            );

            String xmlResponseAssigned = CertificateUtils.signXML(docResponse, privateKeyAssign, id);

            // Valida contra o schema
            XmlContent.validateXmlResponse(xmlResponseAssigned, Schemas.SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO);

            return xmlResponseAssigned;
        }

        // Caso não encontre → gera resposta de erro
        String id = generateRandomID();

        Document docNotFound = createXmlBasicResponse(
                id,
                XmlContent.CDRESPOSTA_LOTE_NAO_ENCONTRADO,
                XmlContent.CDRESPOSTA_LOTE_NAO_ENCONTRADO_DESC
        );

        PrivateKey privateKeyAssign = CertificateUtils.loadPrivateKey(
                ConsultarLoteService.class.getClassLoader().getResource(
                        CertificateUtils.FILE_PRIVATE_KEY_SIGN
                )
        );

        String xmlResponseAssigned = CertificateUtils.signXML(docNotFound, privateKeyAssign, id);

        // Aqui convertemos para retornar no exception
        String xmlResponseString = XmlContent.documentToString(docNotFound);

        // Valida
        XmlContent.validateXmlResponse(xmlResponseAssigned, Schemas.SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO);

        // Lança exceção com XML puro
        throw new EFMockNotFoundException(xmlResponseString);
    }


    private static class CollectingErrorHandler implements ErrorHandler {
        private final HashMap<String, ArrayList<ErroWarningValidacao>> errors = new HashMap<>();
        private final HashMap<String, ArrayList<ErroWarningValidacao>> warnings = new HashMap<>();

        public void error(SAXParseException e) throws SAXException {
            ArrayList<ErroWarningValidacao> list = errors.get(extractFieldName(e.getMessage()));
            if (list != null) {
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Erro", e), extractFieldName(e.getMessage())));
            }else {
                list = new ArrayList<>();
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Erro", e), extractFieldName(e.getMessage())));
            }
            errors.put(extractFieldName(e.getMessage()), list);
            throw e;
        }

        public void fatalError(SAXParseException e) throws SAXException{
            ArrayList<ErroWarningValidacao> list = errors.get(extractFieldName(e.getMessage()));
            if (list != null) {
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Erro", e), extractFieldName(e.getMessage())));
            }else {
                list = new ArrayList<>();
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Erro", e), extractFieldName(e.getMessage())));
            }
            errors.put(extractFieldName(e.getMessage()), list);
            throw e;
        }

        public void warning(SAXParseException e) throws SAXException {
            ArrayList<ErroWarningValidacao> list = warnings.get(extractFieldName(e.getMessage()));
            if (list != null) {
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Advert�ncia", e), extractFieldName(e.getMessage())));
            }else {
                list = new ArrayList<>();
                list.add(new ErroWarningValidacao(XmlContent.CODIGO_ERRO, formatMessage("Advert�ncia", e), extractFieldName(e.getMessage())));
            }
            warnings.put(extractFieldName(e.getMessage()), list);
            throw e;
        }

        public HashMap<String, ArrayList<ErroWarningValidacao>> getErrors() {
            return errors;
        }

        public HashMap<String, ArrayList<ErroWarningValidacao>> getWarnings() {
            return warnings;
        }


        private String formatMessage(String level, SAXParseException exception) {
            String field = extractFieldName(exception.getMessage());

            return String.format("%s at line %d, column %d: %s (Field: %s)",
                    level, exception.getLineNumber(), exception.getColumnNumber(),
                    exception.getMessage(), field);
        }

        private String extractFieldName(String errorMessage) {
            String fieldName = "";
            if (errorMessage != null) {
                java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("'(.*?)'").matcher(errorMessage);
                if (matcher.find()) {
                    fieldName = matcher.group(1);
                }
            }
            return fieldName;
        }
    }


    private static Document readProcessXml(String xmlContent, Document docResponse) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder;
        boolean hasOccurrences = false;
        try {
            builder = factory.newDocumentBuilder();
            NodeList nodeLoteEventosAssincrono =  docResponse.getElementsByTagName(XmlContent.TAG_RETORNO_LOTE_EVENTOS_ASSINCRONO);
            Element retornoLoteEventosAssincrono = null;
            if(nodeLoteEventosAssincrono != null) {
                retornoLoteEventosAssincrono = (Element) nodeLoteEventosAssincrono.item(0);
                Element retornoEventos = docResponse.createElement(XmlContent.TAG_RETORNO_EVENTOS);
                retornoLoteEventosAssincrono.appendChild(retornoEventos);

                try (InputStream xmlStream = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8))) {
                    Document docSent = builder.parse(xmlStream);
                    NodeList eventos = docSent.getElementsByTagName(XmlContent.TAG_EVENTO);

                    for (int i = 0; i < eventos.getLength(); i++) {
                        Element evento = (Element) eventos.item(i);
                        NodeList eFinanceiraList = evento.getElementsByTagName(XmlContent.TAG_EFINANCEIRA);

                        if (eFinanceiraList.getLength() > 0) {
                            Element eFinanceira = (Element) eFinanceiraList.item(0);
                            String namespaceURI = eFinanceira.getNamespaceURI();
                            String schemaPath = Schemas.namespaceToSchemaMap.get(namespaceURI);

                            if (schemaPath == null) {
                                logger.error("Schema not found for namespace: " + namespaceURI);
                                hasOccurrences = registrosValidacao.get(namespaceURI).validar(docResponse, docSent, evento, namespaceURI);
                                continue;
                            }

                            InputStream inputStreamXSD = ConsultarLoteService.class.getClassLoader().getResourceAsStream(schemaPath);
                            if (inputStreamXSD == null) {
                                logger.error("Could not load schema from path: " + schemaPath);

                                hasOccurrences = registrosValidacao.get(namespaceURI).validar(docResponse, docSent, evento, namespaceURI);
                                continue;
                            }

                            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                            Schema schema = schemaFactory.newSchema(new StreamSource(inputStreamXSD));
                            Validator validator = schema.newValidator();
                            CollectingErrorHandler errorHandler = new CollectingErrorHandler();
                            validator.setErrorHandler(errorHandler);
                            try {
                                DOMSource eFinanceiraSource = new DOMSource(eFinanceira);
                                validator.validate(eFinanceiraSource);
                                ResponseUtil.createXmlRetornoEvento(docResponse, evento, null, null, namespaceURI);

                                IValidacao iValidacao =  registrosValidacao.get(namespaceURI);
                                hasOccurrences = iValidacao.validar(docResponse, docSent, evento, namespaceURI);

                            } catch (SAXException | IOException e) {
                                hasOccurrences = true;
                                ValidacaoGeral.addOccurrence(docResponse, errorHandler.getErrors(), errorHandler.getWarnings(), evento.getAttribute("id") + "/");
                                ResponseUtil.createXmlRetornoEvento(docResponse, evento, errorHandler.getErrors(), errorHandler.getWarnings(), namespaceURI);
                                logger.error("Evento " + evento.getAttribute(XmlContent.ATTRIBUTE_ID) + " is invalid: " + e.getMessage());
                            }
                        }
                    }
                } catch (SAXException | IOException e1) {
                    System.out.println(e1.getMessage());
                    logger.error(e1.getMessage());
                }
                return hasOccurrences?modifyCdResposta(docResponse, XmlContent.CDRESPOSTA_CONSULTA_OCORRECIAS, XmlContent.CDRESPOSTA_CONSULTA_OCORRECIAS_DESC):docResponse;
            }
        } catch (ParserConfigurationException e1) {
            logger.error(e1.getMessage());
        }
        return null;
    }


    public static Document modifyCdResposta(Document docResponse, String cdResposta, String descResposta) {
        Element elementCdResposta = (Element) docResponse.getElementsByTagName(XmlContent.TAG_CD_RESPOSTA).item(0);
        elementCdResposta.setTextContent(cdResposta);

        Element elementDescResposta = (Element) docResponse.getElementsByTagName(XmlContent.TAG_DESC_RESPOSTA).item(0);
        elementDescResposta.setTextContent(descResposta);
        return docResponse;
    }



    public static Document createXmlProcessResponse(Document docResponse) {
        NodeList nodeLoteEventosAssincrono =  docResponse.getElementsByTagName(XmlContent.TAG_RETORNO_LOTE_EVENTOS_ASSINCRONO);
        Element retornoLoteEventosAssincrono = null;
        if(nodeLoteEventosAssincrono != null) {
            retornoLoteEventosAssincrono = (Element) nodeLoteEventosAssincrono.item(0);
            Element dadosRecepcaoLote = docResponse.createElement(XmlContent.TAG_DADOS_PROCESSAMENTO_LOTE);
            retornoLoteEventosAssincrono.appendChild(dadosRecepcaoLote);

            LocalDateTime now = LocalDateTime.now();
            Element dhRecepcao = docResponse.createElement(XmlContent.TAG_DH_PROCESSAMENTO);
            dhRecepcao.setTextContent(now.format(FORMATTER));
            dadosRecepcaoLote.appendChild(dhRecepcao);

            Element versaoAplicativoRecepcao = docResponse.createElement(XmlContent.TAG_VERSAO_APLICATIVO_PROCESSAMENTO);
            versaoAplicativoRecepcao.setTextContent(XmlContent.VERSAO);
            dadosRecepcaoLote.appendChild(versaoAplicativoRecepcao);

            return docResponse;
        }

        return null;
    }


    public static Document createXmlBasicResponse(String id, String cdReposta, String descCdResposta, String valorCnpjDeclarante) {

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder;
        Document docResponse = null;
        try {
            dBuilder = dbFactory.newDocumentBuilder();
            docResponse = dBuilder.newDocument();
            Element eFinanceira = docResponse.createElementNS(XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO, XmlContent.TAG_EFINANCEIRA);
            eFinanceira.setAttribute("xmlns", XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO);
            eFinanceira.setAttribute("xmlns:ds", "http://www.w3.org/2000/09/xmldsig#");
            eFinanceira.setAttribute("xmlns:xs", "http://www.w3.org/2001/XMLSchema");

            docResponse.appendChild(eFinanceira);

            Element retornoLoteEventosAssincrono = docResponse.createElementNS(XmlContent.ATTRIBUTE_RETORNO_LOTE_ASSINCRONO, XmlContent.TAG_RETORNO_LOTE_EVENTOS_ASSINCRONO);
            retornoLoteEventosAssincrono.setAttribute(XmlContent.TAG_ID, id);
            eFinanceira.appendChild(retornoLoteEventosAssincrono);

            Element cnpjDeclarante = docResponse.createElement(XmlContent.TAG_CNPJ_DECLARANTE);
            cnpjDeclarante.setTextContent(valorCnpjDeclarante);
            retornoLoteEventosAssincrono.appendChild(cnpjDeclarante);

            Element status = docResponse.createElement(XmlContent.TAG_STATUS);
            retornoLoteEventosAssincrono.appendChild(status);

            Element cdResposta = docResponse.createElement(XmlContent.TAG_CD_RESPOSTA);
            cdResposta.setTextContent(cdReposta);
            status.appendChild(cdResposta);

            Element descResposta = docResponse.createElement(XmlContent.TAG_DESC_RESPOSTA);
            descResposta.setTextContent(descCdResposta);
            status.appendChild(descResposta);


        } catch (ParserConfigurationException e) {
            logger.error(e.getMessage());
        }

        return docResponse;
    }
}
