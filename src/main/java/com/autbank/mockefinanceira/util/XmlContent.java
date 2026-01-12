package com.autbank.mockefinanceira.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class XmlContent {

	private static final Logger logger = LoggerFactory.getLogger(XmlContent.class);
	
	public static final String STATUS_ATIVO = "ATIVO";
	public static final String STATUS_EXCLUIDO = "EXCLUIDO";
	public static final String STATUS_RETIFICADO = "RETIFICADO";
	
	public static final String CNPJ_DECLARANTE = "83133527000111";
	public static final String VERSAO = "1.0.0";
	public static final String ENCODING = "UTF-8";
	public static final String IDENT = "no";
	
	public static final String TAG_ID_CERTIFICADO = "idCertificado";
	public static final String TAG_CHAVE = "chave";
	public static final String TAG_LOTE = "lote";
	public static final String TAG_ID = "id";
	
	public static final String TAG_EVENTO_CADASTRO_DECLARANTE = "evtCadDeclarante";
	public static final String TAG_PAIS_EMISSAO = "PaisEmissao";
	public static final String TAG_INFO_CADASTRO = "infoCadastro";
	public static final String TAG_PAIS = "Pais";
	public static final String TAG_TP_ENDERECO = "tpEndereco";
	public static final String TAG_MUNICIPIO = "municipio";
	public static final String TAG_UF = "UF";
	public static final String TAG_NR_RECIBO = "nrRecibo";
	public static final String TAG_IND_RETIFICACAO = "indRetificacao";
	public static final String TAG_TP_NOME = "tpNome";
	public static final String TAG_PAIS_RESID = "paisResid";
	public static final String TAG_CATEGORIA_DECLARANTE = "CategoriaDeclarante";

	
	public static final String TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA = "evtMovOpFin";
	public static final String TAG_TP_NI = "tpNI";
	public static final String TAG_TP_DECLARADO = "tpDeclarado";
	public static final String TAG_CONTA = "Conta";
	public static final String TAG_REPORTAVEL = "Reportavel";
	public static final String TAG_PAIS_EMISSAO_NIF = "PaisEmissaoNIF";
	public static final String TAG_TP_NOME_DECLARADO = "tpNomeDeclarado";
	public static final String TAG_NOME_OUTROS = "NomeOutros";
	public static final String TAG_NOME_PF = "NomePF";
	public static final String TAG_NOME_PJ = "NomePJ";
	public static final String TAG_DATANASC = "DataNasc";
	public static final String TAG_TP_CONTA = "tpConta";
	public static final String TAG_SUB_TP_CONTA = "subTpConta";
	public static final String TAG_TP_NUM_CONTA = "tpNumConta";
	public static final String TAG_NUM_CONTA = "numConta";
	public static final String TAG_TP_RELACAO_DECLARADO = "tpRelacaoDeclarado";
	public static final String TAG_MOEDA = "moeda";
	public static final String TAG_INTERMEDIARIO = "Intermediario";
	public static final String TAG_NOTITULARES = "NoTitulares";
	public static final String TAG_GIIN = "GIIN";
	public static final String TAG_NIINTERMEDIARIO = "NIIntermediario";
	public static final String TAG_NUMERO_NIF ="NumeroNIF";
	public static final String TAG_DT_ENCERRAMENTO_CONTA = "dtEncerramentoConta";
	public static final String TAG_FUNDO = "Fundo";
	public static final String TAG_CNPJ = "CNPJ";
	public static final String TAG_CPF = "CPF";
	public static final String TAG_TOTCREDITOS_MESMA_TITULARIDADE = "totCreditosMesmaTitularidade";
	public static final String TAG_TOTCREDITOS = "totCreditos";
	public static final String TAG_TOTDEBITOS_MESMA_TITULARIDADE = "totDebitosMesmaTitularidade"; 
	public static final String TAG_TOTDEBITOS = "totDebitos";
	public static final String TAG_ANOMESCAIXA = "anoMesCaixa";
	public static final String TAG_VLR_ULT_DIA = "vlrUltDia";
	public static final String TAG_TOT_PGTOS_ACUM = "totPgtosAcum";
	public static final String TAG_TP_PGTO = "tpPgto";
	public static final String TAG_PGTOS_ACUM = "PgtosAcum";
	public static final String TAG_INFO_CONTA = "infoConta";
	public static final String TAG_PROPRIETARIOS = "Proprietarios";
	public static final String TAG_NIPROPRIETARIO = "NIProprietario";
	public static final String TAG_TP_PROPRIETARIO = "tpProprietario";
	public static final String TAG_IDE_DECLARADO = "ideDeclarado";
	public static final String TAG_NI_DECLARADO = "NIDeclarado";
	public static final String TAG_NIF = "NIF";
	public static final String TAG_PAIS_NACIONALIDADE = "PaisNacionalidade";
	public static final String TAG_NUM_PROC_JUD = "numProcJud";
	public static final String TAG_MEDJUDIC = "MedJudic";
	public static final String TAG_DT_CASSACAO = "dtCassacao";
	public static final String TAG_DT_CONCESSAO = "dtConcessao";
	
	public static final String TAG_EVENTO_ABERTURA_EFINANCEIRA = "evtAberturaeFinanceira";
	public static final String TAG_DT_INICIO = "dtInicio";
	public static final String TAG_DT_FIM = "dtFim";
	public static final String TAG_ABERTURA_MOV_OP_FIN = "AberturaMovOpFin";
	public static final String TAG_ABERTURA_PP = "AberturaPP";
	public static final String TAG_TP_PREV_PRIV = "tpPrevPriv";
	
	public static final String TAG_EVENTO_CADASTRO_INTERMEDIARIO = "evtCadIntermediario";
	
	public static final String TAG_EVENTO_CADASTRO_PATROCINADO = "evtCadPatrocinado";
	public static final String TAG_CATEGORIA_PATROCINADOR = "CategoriaPatrocinador";
	
	public static final String TAG_EVENTO_FECHAMENTO_EFINANCEIRA = "evtFechamentoeFinanceira";
	public static final String TAG_ANO_CAIXA = "anoCaixa";
	public static final String TAG_FECHAMENTO_PP = "FechamentoPP";
	public static final String TAG_FECHAMENTO_MOV_OP_FIN = "FechamentoMovOpFin";
	public static final String TAG_FECHAMENTO_MES = "FechamentoMes";
		
	public static final String TAG_EVENTO_EXCLUSAO = "evtExclusao";
	
	public static final String TAG_EVENTO_EXCLUSAO_EFINANCEIRA = "evtExclusaoeFinanceira";
	
	public static final String TAG_CNPJ_DECLARANTE = "cnpjDeclarante";
	public static final String TAG_CD_RESPOSTA = "cdResposta";
	public static final String TAG_DH_RECEPCAO = "dhRecepcao";
	public static final String TAG_VERSAO_APLICATIVO_RECEPCAO = "versaoAplicativoRecepcao";
	public static final String TAG_DESC_RESPOSTA = "descResposta";
	public static final String TAG_DADOS_RECEPCAO_LOTE = "dadosRecepcaoLote";
	public static final String TAG_PROTOCOLO_ENVIO = "protocoloEnvio";
	public static final String TAG_EFINANCEIRA = "eFinanceira";
	public static final String TAG_RETORNO_LOTE_EVENTOS_ASSINCRONO = "retornoLoteEventosAssincrono";
	public static final String TAG_STATUS = "status";
	public static final String TAG_DADOS_PROCESSAMENTO_LOTE = "dadosProcessamentoLote";
	public static final String TAG_DH_PROCESSAMENTO = "dhProcessamento";
	public static final String TAG_VERSAO_APLICATIVO_PROCESSAMENTO = "versaoAplicativoProcessamentoLote";
	
	public static final String TAG_RETORNO_EVENTOS = "retornoEventos";
	public static final String TAG_EVENTO = "evento";
	public static final String TAG_OCORRENCIAS = "ocorrencias";
	public static final String TAG_OCORRENCIA = "ocorrencia";
	public static final String TAG_CODIGO = "codigo";
	public static final String TAG_DESCRICAO = "descricao";
	public static final String TAG_TIPO = "tipo";
	public static final String TAG_LOCALIZACAO = "localizacao";
	public static final String TAG_RETORNO_EVENTO = "retornoEvento";
	public static final String TAG_IDENTIFICACAO_EMPRESA_DECLARANTE = "identificacaoEmpresaDeclarante";
	public static final String TAG_DADOS_RECEPCAO_EVENTO = "dadosRecepcaoEvento";
	public static final String TAG_TIPO_EVENTO = "tipoEvento";
	public static final String TAG_HASH = "hash";
	public static final String TAG_NRRECIBO = "nrRecibo";
	public static final String TAG_CDRETORNO = "cdRetorno";
	public static final String TAG_DESCRETORNO = "descRetorno";
	public static final String TAG_DADOSREGISTROOCORRENCIAEVENTO = "dadosRegistroOcorrenciaEvento";
	
	
	public static final String CDRESPOSTA_LOTE_EM_PROCESSAMENTO = "1";
	public static final String CDRESPOSTA_LOTE_PROCESSADO_SUCESSO = "2";
	public static final String CDRESPOSTA_LOTE_PROCESSADO_ERROS = "3";
	public static final String CDRESPOSTA_CONSULTA_OCORRECIAS = "4";
	public static final String CDRESPOSTA_LOTE_NAO_ENCONTRADO = "5";
	public static final String CDRESPOSTA_LOTE_NAO_RECEBIDO = "7";
	public static final String CDRESPOSTA_ERRO_INTERNO_EFINANCEIRA = "9";
	
	
	public static final String CDRESPOSTA_LOTE_EM_PROCESSAMENTO_DESC = "O lote ainda est� em processamento pela e-Financeira.";
	public static final String CDRESPOSTA_LOTE_PROCESSADO_SUCESSO_DESC = "O lote foi processado. Todos os eventos foram processados com sucesso.";
	public static final String CDRESPOSTA_LOTE_PROCESSADO_ERROS_DESC = "O lote foi processado. Possui um ou mais eventos com ocorr�ncias.";
	public static final String CDRESPOSTA_CONSULTA_OCORRECIAS_DESC = "A pr�pria consulta possui ocorr�ncias e a busca do lote n�o foi executada. Verificar ocorr�ncias no XML de retorno.";
	public static final String CDRESPOSTA_LOTE_NAO_ENCONTRADO_DESC = "A consulta foi executada, por�m o lote n�o foi encontrado.";
	public static final String CDRESPOSTA_LOTE_NAO_RECEBID0_DESC = "Lote n�o foi recebido, pois possui inconsist�ncias a serem corrigidas.";
	public static final String CDRESPOSTA_ERRO_INTERNO_EFINANCEIRA_DESC = "Erro interno na e-Financeira.";
	

	public static final String ATTRIBUTE_ID = "id";
	public static final String ATTRIBUTE_RETORNO_LOTE_ASSINCRONO = "http://www.eFinanceira.gov.br/schemas/retornoLoteEventosAssincrono/v1_0_0";
	public static final String ATTRIBUTE_RETORNO_LOTE_EVENTO = "http://www.eFinanceira.gov.br/schemas/retornoEvento/v1_3_0";
	
	
	public static final String TIPO_ERRO = "1";
	public static final String TIPO_ADVERTENCIA = "2";
	
	public static final String CODIGO_ERRO = "MS0000";
	public static final String CODIGO_SUCESSO = "0";
	
	public static final String CDERRO = "1";
	public static final String CDERRO_DESC = "ERRO";
	
	public static final String CDSUCESSO = "0";
	public static final String CDSUCESSO_DESC = "SUCESSO";
	

	
	public static String documentToString(Document document) {
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer;
		try {
			transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, XmlContent.IDENT);
			transformer.setOutputProperty(OutputKeys.ENCODING, XmlContent.ENCODING);
			StringWriter writer = new StringWriter();
			transformer.transform(new DOMSource(document), new StreamResult(writer));
			return writer.getBuffer().toString();
		} catch (TransformerException e) {
			logger.error(e.getMessage());
		}
		return null;
	}
	
	
	public static void validateXmlResponse(String xmlResponse, String schemaPath) {
		SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
		InputStream resourceXsdStream = XmlContent.class.getClassLoader().getResourceAsStream(schemaPath);
		Schema schema;
		try {
			schema = schemaFactory.newSchema(new StreamSource(resourceXsdStream));
			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			dbf.setNamespaceAware(true); //validar XSD
			dbf.setSchema(schema);

			Validator validator = schema.newValidator();
			try (InputStream xmlInputStream = new ByteArrayInputStream(xmlResponse.getBytes(XmlContent.ENCODING))) {
				validator.validate(new StreamSource(xmlInputStream));
			} catch (IOException e) {
				logger.error(e.getMessage());
			} 
		} catch (SAXException e1) {
			logger.error(e1.getMessage());
		} 
	}
	
	public static HashMap<String, ArrayList<String>> eventoChave = new HashMap<>();
	static {
	    eventoChave.put(TAG_EVENTO_CADASTRO_DECLARANTE, new ArrayList<>(Arrays.asList(TAG_CNPJ_DECLARANTE)));
	    eventoChave.put(TAG_EVENTO_ABERTURA_EFINANCEIRA, new ArrayList<>(Arrays.asList(TAG_CNPJ_DECLARANTE, TAG_DT_INICIO, TAG_DT_FIM)));
	    eventoChave.put(TAG_EVENTO_FECHAMENTO_EFINANCEIRA, new ArrayList<>(Arrays.asList(TAG_CNPJ_DECLARANTE, TAG_DT_INICIO, TAG_DT_FIM)));
	    eventoChave.put(TAG_EVENTO_EXCLUSAO, new ArrayList<>(Arrays.asList()));
	    eventoChave.put(TAG_EVENTO_EXCLUSAO_EFINANCEIRA, new ArrayList<>(Arrays.asList()));
	    eventoChave.put(TAG_EVENTO_CADASTRO_PATROCINADO, new ArrayList<>(Arrays.asList()));
	    eventoChave.put(TAG_EVENTO_CADASTRO_INTERMEDIARIO, new ArrayList<>(Arrays.asList()));
	    eventoChave.put(TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA, new ArrayList<>(Arrays.asList(TAG_CNPJ_DECLARANTE, TAG_TP_NI, TAG_NI_DECLARADO, TAG_ANOMESCAIXA)));
	}

}
