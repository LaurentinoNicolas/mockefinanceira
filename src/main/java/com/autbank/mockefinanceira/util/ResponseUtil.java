package com.autbank.mockefinanceira.util;


import com.autbank.mockefinanceira.validate.ErroWarningValidacao;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;
import java.util.Random;

public class ResponseUtil {
	
	public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

	private static String generateFormattedNumber() {
		String part1 = generateRandomDigits(9);   
		String part2 = generateRandomDigits(2);   
		String part3 = generateRandomDigits(3);  
		String part4 = generateRandomDigits(4); 
		return String.format("%s-%s-%s-%s-%s", part1, part2, part3, part4, part1);
	}

	private static String generateRandomDigits(int length) {
		Random random = new Random();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < length; i++) {
			sb.append(random.nextInt(10));
		}
		return sb.toString();
	}

	public static String createXmlRetornoEvento(Document docResponse, Element evento, HashMap<String, ArrayList<ErroWarningValidacao>> errors, HashMap<String,
			ArrayList<ErroWarningValidacao>> warnings, String namespaceURI) {
		
		Element elementRetornoEventos = (Element) docResponse.getElementsByTagName(XmlContent.TAG_RETORNO_EVENTOS).item(0);
		Element elementEvent = docResponse.createElement(XmlContent.TAG_EVENTO);
		elementEvent.setAttribute(XmlContent.ATTRIBUTE_ID, evento.getAttribute(XmlContent.ATTRIBUTE_ID));
		elementRetornoEventos.appendChild(elementEvent);
		
		Element eFinanceira = docResponse.createElementNS(XmlContent.ATTRIBUTE_RETORNO_LOTE_EVENTO, XmlContent.TAG_EFINANCEIRA);
		elementEvent.appendChild(eFinanceira);
		Element elementRetornoEvento = docResponse.createElement(XmlContent.TAG_RETORNO_EVENTO);
		Element elementEmpresaDeclarante = docResponse.createElement(XmlContent.TAG_IDENTIFICACAO_EMPRESA_DECLARANTE);
		elementEmpresaDeclarante.setTextContent("");
		elementRetornoEvento.appendChild(elementEmpresaDeclarante);
		eFinanceira.appendChild(elementRetornoEvento);
		Element elementDadosRecepcaoEvento = docResponse.createElement(XmlContent.TAG_DADOS_RECEPCAO_EVENTO);
		elementRetornoEvento.appendChild(elementDadosRecepcaoEvento);
		Element elementDHRecepcao = docResponse.createElement(XmlContent.TAG_DH_RECEPCAO);
		elementDadosRecepcaoEvento.appendChild(elementDHRecepcao);
		LocalDateTime now = LocalDateTime.now();
		elementDHRecepcao.setTextContent(now.format(FORMATTER));
		Element elementDHProcessamento = docResponse.createElement(XmlContent.TAG_DH_PROCESSAMENTO);
		elementDadosRecepcaoEvento.appendChild(elementDHProcessamento);
		elementDHProcessamento.setTextContent(now.format(FORMATTER));
		Element elementTipoEvento = docResponse.createElement(XmlContent.TAG_TIPO_EVENTO);
		elementDadosRecepcaoEvento.appendChild(elementTipoEvento);
		elementTipoEvento.setTextContent(Schemas.namespaceToTipoEvento.get(namespaceURI));
		Element elementHash = docResponse.createElement(XmlContent.TAG_HASH);
		elementDadosRecepcaoEvento.appendChild(elementHash);
		elementHash.setTextContent("/33htylc4cxZkRcUL6mO71x9LlviSWmbzR4qP2VFwoI="); //fixo, n�o � validado
		Element elementNrRecibo = docResponse.createElement(XmlContent.TAG_NRRECIBO);
		elementDadosRecepcaoEvento.appendChild(elementNrRecibo);
		String nrRecibo = generateFormattedNumber();
		elementNrRecibo.setTextContent(nrRecibo);
		
		Element elementStatus = docResponse.createElement(XmlContent.TAG_STATUS);
		elementRetornoEvento.appendChild(elementStatus);
		Element elementCdRetorno = docResponse.createElement(XmlContent.TAG_CDRETORNO);
		elementStatus.appendChild(elementCdRetorno);
		Element elementDescRetorno = docResponse.createElement(XmlContent.TAG_DESCRETORNO);
		elementStatus.appendChild(elementDescRetorno);
		
		
		if (errors.size() > 0 || warnings.size() > 0) {
			elementCdRetorno.setTextContent(XmlContent.CDERRO);
			elementDescRetorno.setTextContent(XmlContent.CDERRO_DESC);
			Element elementDadosRegistroOcorrencias = docResponse.createElement(XmlContent.TAG_DADOSREGISTROOCORRENCIAEVENTO);
			elementRetornoEvento.appendChild(elementDadosRegistroOcorrencias);
			Element elementTagOcorrencias = docResponse.createElement(XmlContent.TAG_OCORRENCIAS);
			elementDadosRegistroOcorrencias.appendChild(elementTagOcorrencias);

			if (errors.size() > 0) {
				for (Entry<String, ArrayList<ErroWarningValidacao>> entry : errors.entrySet()) {
					ArrayList<ErroWarningValidacao> list = entry.getValue();
					for (int i = 0; i < entry.getValue().size(); i++) {
						Element elementOcorrencia = docResponse.createElement(XmlContent.TAG_OCORRENCIA);
						elementTagOcorrencias.appendChild(elementOcorrencia);
						Element elementCodigo = docResponse.createElement(XmlContent.TAG_CODIGO);
						elementCodigo.setTextContent(list.get(i).getCodigo());
						elementOcorrencia.appendChild(elementCodigo);

						Element elementDescricao = docResponse.createElement(XmlContent.TAG_DESCRICAO);
						elementDescricao.setTextContent(list.get(i).getMensagem());
						elementOcorrencia.appendChild(elementDescricao);

						Element elementTipo = docResponse.createElement(XmlContent.TAG_TIPO);
						elementTipo.setTextContent(XmlContent.TIPO_ERRO);
						elementOcorrencia.appendChild(elementTipo);

						Element elementLocalizacao = docResponse.createElement(XmlContent.TAG_LOCALIZACAO);
						elementLocalizacao.setTextContent(entry.getKey());
						elementOcorrencia.appendChild(elementLocalizacao);
					}
				}
			}
			
			if (warnings.size() > 0 ) {
				for (Entry<String, ArrayList<ErroWarningValidacao>> entry : warnings.entrySet()) {
					ArrayList<ErroWarningValidacao> list = entry.getValue();
					for (int i = 0; i < entry.getValue().size(); i++) {
						Element elementOcorrencia = docResponse.createElement(XmlContent.TAG_OCORRENCIA);
						elementTagOcorrencias.appendChild(elementOcorrencia);
						Element elementCodigo = docResponse.createElement(XmlContent.TAG_CODIGO);
						elementCodigo.setTextContent(list.get(i).getCodigo());
						elementOcorrencia.appendChild(elementCodigo);

						Element elementDescricao = docResponse.createElement(XmlContent.TAG_DESCRICAO);
						elementDescricao.setTextContent(list.get(i).getMensagem());
						elementOcorrencia.appendChild(elementDescricao);

						Element elementTipo = docResponse.createElement(XmlContent.TAG_TIPO);
						elementTipo.setTextContent(XmlContent.TIPO_ADVERTENCIA);
						elementOcorrencia.appendChild(elementTipo);

						Element elementLocalizacao = docResponse.createElement(XmlContent.TAG_LOCALIZACAO);
						elementLocalizacao.setTextContent(entry.getKey());
						elementOcorrencia.appendChild(elementLocalizacao);
					}
				}
			}
		}else {
			elementCdRetorno.setTextContent(XmlContent.CDSUCESSO);
			elementDescRetorno.setTextContent(XmlContent.CDSUCESSO_DESC);
		}
		
		return nrRecibo;

	}
}
