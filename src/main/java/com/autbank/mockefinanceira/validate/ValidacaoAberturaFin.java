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

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.regex.Pattern;

public class ValidacaoAberturaFin implements IValidacao {

	private static final Logger logger = LoggerFactory.getLogger(ValidacaoAberturaFin.class);

	HashMap<String, ArrayList<ErroWarningValidacao>> errors;
	HashMap<String, ArrayList<ErroWarningValidacao>> warnings;
	public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");


	private void putError(String tag, String mensagem, String codigo, String localizacao) {	
		ArrayList<ErroWarningValidacao> list = errors.get(tag);
		if (list == null) {
			list = new ArrayList<>(); 
		}
		list.add(new ErroWarningValidacao(codigo, mensagem, localizacao)); 
		errors.put(tag, list);
	}

	private boolean validaVersao(String namespace) {
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_ABERTURA_EFINANCEIRA)){
			putError(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA, 
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);
			return false;
		}
		return true;
	}



	private void validId(String id) {

		// --- Validação do padrão do ID ---
		String pattern = "^ID\\d{18}$";
		if (!Pattern.matches(pattern, id)) {
			putError(XmlContent.ATTRIBUTE_ID,
					"O id deve conter 20 caracteres, sendo eles: \"ID\" + Número sequencial com 18 posições.",
					"MS1066", XmlContent.ATTRIBUTE_ID);
		}

		try {
			// No banco era id.substring(2)
			// Mas no arquivo você grava o ID completo (ex: ID000000...), correto.
			// Portanto buscamos exatamente o ID completo.
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(id, XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);

			if (evento.isPresent()) {

				String nrRecibo = evento.get()[3]; // coluna NRRECIBO

				putError(XmlContent.ATTRIBUTE_ID,
						"Evento rejeitado pois já existe no sistema um evento com o mesmo identificador (tag id) e mesmo tipo, "
								+ "com número do recibo + " + nrRecibo + ".",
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

	private void validCpf(NodeList cpfNodeList) {
		if (cpfNodeList != null) {
			for(int i = 0; i < cpfNodeList.getLength(); i++) {
				if (!Validador.ehCpfValido(cpfNodeList.item(i).getTextContent())) {
					putError(XmlContent.TAG_CPF, 
							"CPF Invalido",
							"MS1057", XmlContent.TAG_CPF);
				}
			}
		}
	}

	private void validCnpj(String cnpj, String tag) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(tag, 
					"CNPJ invalido",
					"MS1002", tag);
		}
	}

	private void validDtFim(String dtFim, String dtInicio) {
		LocalDate dtFimLocalDate = LocalDate.parse(dtFim, FORMATTER);
		LocalDate dtInicioLocalDate = LocalDate.parse(dtInicio, FORMATTER);
		if (dtInicioLocalDate.isAfter(dtFimLocalDate)) {
			putError(XmlContent.TAG_DT_FIM, 
					"A data de fim deve ser posterior ou igual � data de in�cio.", 
					"MS1010", XmlContent.TAG_DT_FIM);
		}
		if ((dtInicioLocalDate.getMonthValue() + 5) != dtFimLocalDate.getMonthValue()) {
			putError(XmlContent.TAG_DT_FIM, 
					"O per�odo (data inicial e final) informado deve corresponder a um semestre, com exce��o nos casos em que a empresa foi aberta ou encerrada dentro do semestre (neste caso, informar a data de abertura na data inicial ou a data de encerramento na data final).", 
					"MS1008", XmlContent.TAG_DT_FIM);
		}
	}

	private void validUF(NodeList ufNodeList) {
		if (ufNodeList != null) {
			for (int i = 0; i < ufNodeList.getLength(); i++) {
				if (!ValidacaoTabelas.ufCodibgeList.contains(ufNodeList.item(i).getTextContent())) {
					putError(XmlContent.TAG_UF, 
							"UF inv�lida", 
							"MS2013", XmlContent.TAG_UF);
				}
			}
		}	
	} 

	
	private void validModalidade(Node aberturaPPNode, Node aberturaMovOpFin) {
		if (aberturaPPNode == null && aberturaMovOpFin == null) {
			putError(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA, 
					"Deve ser informada a abertura de pelo menos uma das modalidades (Previd�ncia Privada ou Opera��es Financeiras).", 
					"MS1069", XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);
		}
	}


	private void validIndRetificacao(String indRetificacao, String cnpjDeclarante, String dtInicio, String dtFim) {
		boolean notFound = false;

		try {
			// ---- CONSULTA 1 ----
			String chave = cnpjDeclarante + dtInicio + dtFim;
			Optional<String[]> eventoOriginal =
					FileDatabaseEvento.findEventoAtivoPorChave(chave, XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);

			// CASO indRetificacao != 1 → precisa existir evento
			if (!indRetificacao.equals("1") && eventoOriginal.isEmpty()) {
				notFound = true;
				putError(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006", XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);

				putError(XmlContent.TAG_NR_RECIBO,
						"Não foi localizado um evento ativo para o recibo de entrega informado ou o evento não tem o mesmo tipo/identificação.",
						"MS1004", XmlContent.TAG_NR_RECIBO);

				// CASO indRetificacao = 1 → não pode existir outro igual
			} else if (indRetificacao.equals("1") && eventoOriginal.isPresent()) {

				putError(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA,
						"Já existe eFinanceira para esta empresa no período informado.",
						"MS1034", XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);
			}

			// ---- CONSULTA 2 ---- (prefixo do CNPJ)
			Optional<String[]> eventoMesmoCnpj =
					FileDatabaseEvento.findEventoAtivoPorChavePrefixo(cnpjDeclarante, XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);

			if (eventoMesmoCnpj.isPresent() && !notFound) {
				putError(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA,
						"O semestre informado na retificação não corresponde ao mesmo do evento original.",
						"MS1194", XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}



	private void validInfoDeclarante (String cnpjDeclarante) {
		try {
			Optional<String[]> encontrado = FileDatabaseEvento.findEventoAtivoPorChaveEEvento(
					XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE,
					cnpjDeclarante
			);

			if (encontrado.isEmpty()) {
				putError(
						XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA,
						"Deve ser enviado o Evento de Informações da Empresa Declarante antes do envio deste evento.",
						"MS1007",
						XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA
				);
			}

		} catch (IOException e) {
			logger.error("Erro lendo arquivo EVENTOS.txt: " + e.getMessage());
		}
	}
	
	private void validTpPrevPriv(Node tpPrevPriv) {
		if (tpPrevPriv != null && !ValidacaoTabelas.codTpPrevPriv.contains(tpPrevPriv.getTextContent())) {
			putError(XmlContent.TAG_TP_PREV_PRIV, 
					"Institui��o n�o habilitada para envio de informa��es de Previd�ncia Privada.", 
					"MS1032", XmlContent.TAG_TP_PREV_PRIV);
		}
	}
	 
	@Override
	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		Element element = null;
		String id = null;
		if (validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				validNrRecibo(docSent.getElementsByTagName(XmlContent.TAG_NR_RECIBO).item(0), 
						indRetificacao);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante, XmlContent.TAG_CNPJ_DECLARANTE);
				validInfoDeclarante(cnpjDeclarante);
				validModalidade(docSent.getElementsByTagName(XmlContent.TAG_ABERTURA_PP).item(0), docSent.getElementsByTagName(XmlContent.TAG_ABERTURA_MOV_OP_FIN).item(0));
				String dtInicio = docSent.getElementsByTagName(XmlContent.TAG_DT_INICIO).item(0).getTextContent();
				String dtFim = docSent.getElementsByTagName(XmlContent.TAG_DT_FIM).item(0).getTextContent();
				validDtFim(dtFim, dtInicio);
				validIndRetificacao(indRetificacao, cnpjDeclarante, dtInicio, dtFim);
				validCnpj(docSent.getElementsByTagName(XmlContent.TAG_CNPJ).item(0).getTextContent(), XmlContent.TAG_CNPJ);
				validTpPrevPriv(docSent.getElementsByTagName(XmlContent.TAG_TP_PREV_PRIV).item(0));
				validCpf(docSent.getElementsByTagName(XmlContent.TAG_CPF));
				validUF(docSent.getElementsByTagName(XmlContent.TAG_UF));
			}
		}
		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;

	}

}
