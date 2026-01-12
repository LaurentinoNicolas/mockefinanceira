package com.autbank.mockefinanceira.validate;


import com.autbank.mockefinanceira.db.FileDatabaseEvento;
import com.autbank.mockefinanceira.util.XmlContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;

public class ValidacaoGeral {
	
	private static final Logger logger = LoggerFactory.getLogger(ValidacaoGeral.class);

	public static Document addOccurrence(Document docResponse, HashMap<String, ArrayList<ErroWarningValidacao>> errors, 
			HashMap<String, ArrayList<ErroWarningValidacao>> warnings, String eventoId) {

		Element elementStatus = (Element) docResponse.getElementsByTagName(XmlContent.TAG_STATUS).item(0);
		if (docResponse.getElementsByTagName(XmlContent.TAG_OCORRENCIAS).getLength() == 0) {
			Element elementOcorrencias = docResponse.createElement(XmlContent.TAG_OCORRENCIAS);
			elementStatus.appendChild(elementOcorrencias);
		}
		Element elementOcorrencias = (Element) docResponse.getElementsByTagName(XmlContent.TAG_OCORRENCIAS).item(0);

		for (Entry<String, ArrayList<ErroWarningValidacao>> entry : errors.entrySet()) {
			ArrayList<ErroWarningValidacao> list = entry.getValue();
			for (int i = 0; i < entry.getValue().size(); i++) {
				Element elementOcorrencia = docResponse.createElement(XmlContent.TAG_OCORRENCIA);
				elementOcorrencias.appendChild(elementOcorrencia);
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
				elementLocalizacao.setTextContent(eventoId + entry.getKey());
				elementOcorrencia.appendChild(elementLocalizacao);
			}
		}

		for (Entry<String, ArrayList<ErroWarningValidacao>> entry : warnings.entrySet()) {
			ArrayList<ErroWarningValidacao> list = entry.getValue();
			for (int i = 0; i < entry.getValue().size(); i++) {
				Element elementOcorrencia = docResponse.createElement(XmlContent.TAG_OCORRENCIA);
				elementOcorrencias.appendChild(elementOcorrencia);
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
				elementLocalizacao.setTextContent(eventoId + entry.getKey());
				elementOcorrencia.appendChild(elementLocalizacao);
			}
		}

		return docResponse;
	}


	public static void storeEachEventDatabaseInMemory(Element eventoElement, String id, String evento, String nrRecibo) {

		try {
			// Monta a chave concatenando os campos configurados para o evento
			StringBuilder chaveBuilder = new StringBuilder();

			XmlContent.eventoChave.get(evento)
					.forEach(item ->
							chaveBuilder.append(
									eventoElement.getElementsByTagName(item).item(0).getTextContent()
							)
					);

			String chave = chaveBuilder.toString().isEmpty() ? "" : chaveBuilder.toString();

			// Salvando no arquivo (substitui o INSERT)
			FileDatabaseEvento.save(
					id,
					evento,
					chave,
					nrRecibo,
					XmlContent.STATUS_ATIVO
			);

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}


}
