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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.regex.Pattern;

public class ValidacaoFechamentoFin implements IValidacao {

	private static final Logger logger = LoggerFactory.getLogger(ValidacaoFechamentoFin.class);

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
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_FECHAMENTO_EFINANCEIRA)){
			putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA,
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
			return false;
		}
		return true;
	}

	private void validId(String id) {

		// Validação do padrão do ID
		String pattern = "^ID\\d{18}$";
		if (!Pattern.matches(pattern, id)) {
			putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA,
					"O id deve conter 20 caracteres, sendo eles: \"ID\" + Número sequencial com 18 posições.",
					"MS1066",
					XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
		}

		try {
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(
							id,
							XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA
					);

			if (evento.isPresent()) {
				String nrRecibo = evento.get()[3]; // NRRECIBO no arquivo

				putError(XmlContent.ATTRIBUTE_ID,
						"Evento rejeitado pois já existe no sistema um evento com o mesmo identificador (tag id) e mesmo tipo, com número do recibo + "
								+ nrRecibo + ".",
						"MS1001",
						XmlContent.ATTRIBUTE_ID);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}


	private void validCnpj(String cnpj, String tag) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(tag, 
					"CNPJ inv�lido", 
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


	private void validIndRetificacao(String indRetificacao, String cnpjDeclarante, String dtInicio, String dtFim) {

		try {
			String chave = cnpjDeclarante + dtInicio + dtFim;

			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChaveEEvento(
							chave,
							XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA
					);

			boolean existe = evento.isPresent();

			// Caso não seja retificação e não exista evento → erro MS1006
			if (!indRetificacao.equals("1") && !existe) {
				putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006",
						XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
			}

			// Caso seja original (1) e já exista evento → erro MS1212
			if (indRetificacao.equals("1") && existe) {

				String nrRecibo = evento.get()[3]; // Campo NRRECIBO

				putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA,
						"Já existe evento de fechamento para esta empresa no período informado, com o número do recibo "
								+ nrRecibo + ". Caso seja necessário realizar novo fechamento, deve ser enviada retificação deste evento.",
						"MS1212",
						XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}



	private void validModalidade(Node fechamentoPPNode, Node fechamentoMovOpFin) {
		if (fechamentoPPNode == null && fechamentoMovOpFin == null) {
			putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA, 
					"� preciso informar o fechamento de pelo menos uma das modalidades: Previd�ncia Privada ou Opera��o Financeira.", 
					"MS1118", XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
		}
	}


	private void validEventoAbertura(String cnpjDeclarante, String dtInicio) {

		try {
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChavePrefixo(
							cnpjDeclarante + dtInicio,   // prefixo
							XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA
					);

			if (evento.isEmpty()) {
				putError(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA,
						"Não existe eFinanceira aberta para o período informado.",
						"MS1009",
						XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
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

	private void validAnoMesCaixa(Node fechamentoNode) {
		if (fechamentoNode != null) {
			HashSet<String> seenValues = new HashSet<>();
			NodeList children = fechamentoNode.getChildNodes();
			for (int i = 0; i < children.getLength(); i++) {
				Node child = children.item(i);
				if (child.getNodeType() == Node.ELEMENT_NODE && XmlContent.TAG_FECHAMENTO_MES.equals(child.getNodeName())) {
					NodeList subChildren = child.getChildNodes();
					for (int j = 0; j < subChildren.getLength(); j++) {
						Node subChild = subChildren.item(j);
						if (subChild.getNodeType() == Node.ELEMENT_NODE && XmlContent.TAG_ANOMESCAIXA.equals(subChild.getNodeName())) {
							String value = subChild.getTextContent().trim();
							if (!seenValues.add(value)) {
								putError(fechamentoNode.getNodeName(), 
										"J� existe outra tag anoMesCaixa com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
										"MS1102", fechamentoNode.getNodeName());
							}
						}
					}
				}
			}
		} 
	}


	@Override
	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		Element element = null;
		String id = null;
		if(validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante, XmlContent.TAG_CNPJ_DECLARANTE);
				String dtFim = docSent.getElementsByTagName(XmlContent.TAG_DT_FIM).item(0).getTextContent();
				String dtInicio = docSent.getElementsByTagName(XmlContent.TAG_DT_INICIO).item(0).getTextContent();
				validDtFim(dtFim, dtInicio);
				validEventoAbertura(cnpjDeclarante, dtInicio);
				validModalidade(docSent.getElementsByTagName(XmlContent.TAG_FECHAMENTO_PP).item(0), 
						docSent.getElementsByTagName(XmlContent.TAG_FECHAMENTO_MOV_OP_FIN).item(0));
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				validIndRetificacao(indRetificacao, cnpjDeclarante, dtInicio, dtFim);
				validNrRecibo(docSent.getElementsByTagName(XmlContent.TAG_NR_RECIBO).item(0), 
						indRetificacao);
				validAnoMesCaixa(docSent.getElementsByTagName(XmlContent.TAG_FECHAMENTO_PP).item(0));
				validAnoMesCaixa(docSent.getElementsByTagName(XmlContent.TAG_FECHAMENTO_MOV_OP_FIN).item(0));
			}
		}
		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_FECHAMENTO_EFINANCEIRA, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;

	}

}
