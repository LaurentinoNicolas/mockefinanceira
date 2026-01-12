package com.autbank.mockefinanceira.validate;


import com.autbank.mockefinanceira.db.FileDatabaseEvento;
import com.autbank.mockefinanceira.util.ResponseUtil;
import com.autbank.mockefinanceira.util.Schemas;
import com.autbank.mockefinanceira.util.Validador;
import com.autbank.mockefinanceira.util.XmlContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.regex.Pattern;

public class ValidacaoCadIntermediario implements IValidacao{
	
	private static final Logger logger = LoggerFactory.getLogger(ValidacaoCadIntermediario.class);

	HashMap<String, ArrayList<ErroWarningValidacao>> errors;
	HashMap<String, ArrayList<ErroWarningValidacao>> warnings;

	private void putError(String tag, String mensagem, String codigo, String localizacao) {	
		ArrayList<ErroWarningValidacao> list = errors.get(tag);
		if (list == null) {
			list = new ArrayList<>(); 
		}
		list.add(new ErroWarningValidacao(codigo, mensagem, localizacao)); 
		errors.put(tag, list);
	}

	private boolean validaVersao(String namespace) {
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_CADASTRO_INTERMEDIARIO)){
			putError(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO,
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);
			return false;
		}
		return true;
	}

	private void validId(String id) {

		// Validação do padrão do ID
		String pattern = "^ID\\d{18}$";
		if (!Pattern.matches(pattern, id)) {
			putError(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO,
					"O id deve conter 20 caracteres, sendo eles: \"ID\" + Número sequencial com 18 posições.",
					"MS1066", XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);
		}

		try {
			// No SQL você usava id.substring(2) ----- MAS no arquivo ID está completo.
			// Portanto a comparação é feita com o ID inteiro, igual você salva.
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(
							id,
							XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO
					);

			if (evento.isPresent()) {

				String nrRecibo = evento.get()[3]; // NRRECIBO no arquivo

				putError(XmlContent.ATTRIBUTE_ID,
						"Evento rejeitado pois já existe no sistema um evento com o mesmo identificador (tag id) e mesmo tipo, com número do recibo + "
								+ nrRecibo + ".",
						"MS1001", XmlContent.ATTRIBUTE_ID);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}


	private void validNrRecibo(Node nrRecibo, String indRetificacao) {
		if (indRetificacao.equals("1") && nrRecibo != null && nrRecibo.getTextContent() != null && !nrRecibo.getTextContent().isEmpty()){
			putError(XmlContent.TAG_NR_RECIBO, 
					"O n�mero do recibo n�o deve ser informado em arquivos originais. campo n�o pode ser preenchido se indRetificacao = 1 (arquivo original)", 
					"MS1123", XmlContent.TAG_NR_RECIBO);
		}else if (!indRetificacao.equals("1") && (nrRecibo == null || nrRecibo.getTextContent() == null || nrRecibo.getTextContent().isEmpty())){
			putError(XmlContent.TAG_NR_RECIBO, 
					" O n�mero do recibo � obrigat�rio. Favor informar o n�mero do recibo do evento que est� sendo retificado", 
					"MS1005", XmlContent.TAG_NR_RECIBO);
		}	
	}
	

	private void validCnpj(String cnpj, String tag) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(tag, 
					"CNPJ Inv�lido", 
					"MS1002", tag);
		}
	}


	private void validGIINNIIntermediario(Node giinNode, Node niIntermediarioNode) {
		if (giinNode == null || niIntermediarioNode == null) {
			putError(XmlContent.TAG_GIIN, 
					"Obrigat�rio informar o GIIN ou o NI do Intermedi�rio.", 
					"MS1085", XmlContent.TAG_GIIN);
		}
		if(giinNode != null) {
			String regex = "^[A-NP-Z0-9]{6}\\.[A-NP-Z0-9]{5}\\.(LE|SL|ME|BR|SP|SF|SD|SS|SB)\\.\\d{3}$";
			Pattern pattern = Pattern.compile(regex);
			if(!pattern.matcher(giinNode.getTextContent()).matches()) {
				putError(XmlContent.TAG_GIIN, 
						"GIIN inv�lido.", 
						"MS1125", XmlContent.TAG_GIIN);
			}
		}
	}

	private void validTpNI(Node tpNi, Node niIntermediarioNode) {
		if (tpNi == null && niIntermediarioNode != null) {
			putError(XmlContent.TAG_TP_NI, 
					"Obrigat�rio informar o tipo do NI.", 
					"MS1086", XmlContent.TAG_TP_NI);
		}
	}

	private void validNI(Node niNode, Node tpNINode) {
		if (niNode != null && tpNINode != null) {
			if (tpNINode.getTextContent().equals("1") && !Validador.ehCpfValido(niNode.getTextContent())) {
				putError(XmlContent.TAG_NIINTERMEDIARIO, 
						"CPF inv�lido", 
						"MS1057", XmlContent.TAG_NIINTERMEDIARIO);
			}else if (tpNINode.getTextContent().equals("2") && !Validador.ehCnpjValido(niNode.getTextContent())) {
				putError(XmlContent.TAG_NIINTERMEDIARIO, 
						"CNPJ inv�lido", 
						"MS1002", XmlContent.TAG_NIINTERMEDIARIO);
			}else if (tpNINode.getTextContent().equals("99")) {
				String regex = "^SEMNI[A-Za-z0-9]{20}$";
				if(niNode.getTextContent().matches(regex)) {
					putError(XmlContent.TAG_NIINTERMEDIARIO, 
							"O campo deve ser informado com o valor \"SEMNI\" + c�digo de at� 20 caracteres livremente gerado/controlado por parte da entidade declarante para cada FFI N�o participante", 
							"MS1130", XmlContent.TAG_NIINTERMEDIARIO);
				}
			}
		}

	}

	private void validPais(Node nodePais, String tag) {
		if (nodePais != null && !ValidacaoTabelas.codPaisList.contains(nodePais.getTextContent())){
			putError(tag, 
					"Pa�s Inv�lido", 
					"MS2004", tag);
		}
	}


	private void validInfoDeclarante(String cnpjDeclarante) {

		try {
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChaveEEvento(
							cnpjDeclarante,
							XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE
					);

			if (evento.isEmpty()) {
				putError(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO,
						"Deve ser enviado o Evento de Informações da Empresa Declarante antes do envio deste evento.",
						"MS1007", XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}


	private void validIndRetificacao(String indRetificacao, String cnpjDeclarante) {

		try {
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChaveEEvento(
							cnpjDeclarante,
							XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO
					);

			boolean exists = evento.isPresent();

			if (!indRetificacao.equals("1") && !exists) {
				putError(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006", XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);

			} else if (indRetificacao.equals("1") && exists) {

				String nrRecibo = evento.get()[3]; // NRRECIBO

				putError(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO,
						"Evento rejeitado pois já existe no sistema um evento com mesma chave (" + cnpjDeclarante +
								"), com número do recibo " + nrRecibo + ". Caso deseje realizar alguma alteração, gere um evento retificador.",
						"MS0023", XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}




	@Override
	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		Element element = null;
		String id = null;
		if (validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante, XmlContent.TAG_CNPJ_DECLARANTE);
				validInfoDeclarante(cnpjDeclarante);
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				validIndRetificacao(indRetificacao, cnpjDeclarante);
				validNrRecibo(docSent.getElementsByTagName(XmlContent.TAG_NR_RECIBO).item(0), indRetificacao);
				Node niIntermediarioNode = docSent.getElementsByTagName(XmlContent.TAG_NIINTERMEDIARIO).item(0);
				validGIINNIIntermediario(docSent.getElementsByTagName(XmlContent.TAG_GIIN).item(0), 
						niIntermediarioNode);
				Node tpNiNode = docSent.getElementsByTagName(XmlContent.TAG_TP_NI).item(0);
				validTpNI(tpNiNode, niIntermediarioNode);
				validNI(niIntermediarioNode, tpNiNode);
				validPais(docSent.getElementsByTagName(XmlContent.TAG_PAIS).item(0), XmlContent.TAG_PAIS);
				validPais(docSent.getElementsByTagName(XmlContent.TAG_PAIS_EMISSAO).item(0), XmlContent.TAG_PAIS_EMISSAO);
			}
		}

		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;
	}

}
