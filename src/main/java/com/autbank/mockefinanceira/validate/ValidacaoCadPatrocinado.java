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

public class ValidacaoCadPatrocinado implements IValidacao {

	private static final Logger logger = LoggerFactory.getLogger(ValidacaoCadPatrocinado.class);

	HashMap<String, ArrayList<ErroWarningValidacao>> errors;
	HashMap<String, ArrayList<ErroWarningValidacao>> warnings;
	
	private static final Pattern GIIN_VALIDATION_PATTERN = Pattern.compile("^[A-NP-Z0-9]{6}\\.$");


	private void putError(String tag, String mensagem, String codigo, String localizacao) {	
		ArrayList<ErroWarningValidacao> list = errors.get(tag);
		if (list == null) {
			list = new ArrayList<>(); 
		}
		list.add(new ErroWarningValidacao(codigo, mensagem, localizacao)); 
		errors.put(tag, list);
	}

	private boolean validaVersao(String namespace) {
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_CADASTRO_PATROCINADO)){
			putError(XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO,
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO);
			return false;
		}
		return true;
	}

	private void validId(String id) {

		// Validação do padrão do ID
		String pattern = "^ID\\d{18}$";
		if (!Pattern.matches(pattern, id)) {
			putError(XmlContent.ATTRIBUTE_ID,
					"O id deve conter 20 caracteres, sendo eles: \"ID\" + Número sequencial com 18 posições.",
					"MS1066", XmlContent.ATTRIBUTE_ID);
			return;
		}

		try {
			// No arquivo o ID está completo, então não usa mais substring.
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(
							id,
							XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO
					);

			if (evento.isPresent()) {

				String nrRecibo = evento.get()[3]; // NRRECIBO no arquivo

				putError(XmlContent.ATTRIBUTE_ID,
						"Evento rejeitado pois já existe no sistema um evento com o mesmo identificador (tag id) e mesmo tipo, com número do recibo "
								+ nrRecibo + ".",
						"MS1001", XmlContent.ATTRIBUTE_ID);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}



	private void validCnpj(String cnpj, String tag) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(tag, 
					"CNPJ Inv�lido", 
					"MS1002", tag);
		}
	}

	private void validCategoriaPatrocinador(Node categoriaPatrocinadorNode) {
		if (categoriaPatrocinadorNode != null && !ValidacaoTabelas.codCategoriaPatrocinador.contains(categoriaPatrocinadorNode.getTextContent())) {
			putError(XmlContent.TAG_CATEGORIA_PATROCINADOR, 
					"Categoria de Patrocinador inv�lido", 
					"MS2020", XmlContent.TAG_CATEGORIA_PATROCINADOR);
		}
	}

	private void validPaisBr(NodeList paisResidNodeList) {
		if (paisResidNodeList != null && paisResidNodeList.getLength() > 0) {
			for (int i =0; i < paisResidNodeList.getLength(); i++) {
				NodeList paisList = paisResidNodeList.item(i).getChildNodes();
				boolean hasBR = false;
				if (paisList != null) {
					for(int j=0; j < paisList.getLength(); j++) {
						if (paisList.item(j).getTextContent().equals("BR")) {
							hasBR = true;
							break;
						}
					}
				}
				if (!hasBR) {
					putError(XmlContent.TAG_TP_NOME, 
							"O campo deve conter pelo menos um registro preenchido com BR", 
							"MS1173", XmlContent.TAG_TP_NOME);
				}
			}
		}
	}

	private void validTpEndereco(NodeList nodeTpEnderecoList) {
		for(int j=0; j < nodeTpEnderecoList.getLength(); j++) {
			if (!ValidacaoTabelas.tpEnderecoList.contains(nodeTpEnderecoList.item(j).getTextContent())) {
				putError(XmlContent.TAG_TP_ENDERECO, 
						"Tipo de endere�o inv�lido", 
						"MS2022", XmlContent.TAG_TP_ENDERECO);
			}
		}
	}

	private void validPais(NodeList nodePaisList) {
		if (nodePaisList != null && nodePaisList.getLength() > 0) {
			for (int i = 0; i < nodePaisList.getLength(); i++) {
				if (nodePaisList.item(i) != null && !ValidacaoTabelas.codPaisList.contains(nodePaisList.item(i).getTextContent())){
					putError(XmlContent.TAG_PAIS, 
							"Pa�s Inv�lido", 
							"MS2004", XmlContent.TAG_PAIS);
				}
			}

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
				putError(XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO,
						"Deve ser enviado o Evento de Informações da Empresa Declarante antes do envio deste evento.",
						"MS1007",
						XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO);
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
							XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO
					);

			boolean existe = evento.isPresent();

			// Caso não seja retificador ("1") e não exista evento → erro MS1006
			if (!indRetificacao.equals("1") && !existe) {
				putError(XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006",
						XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO);
			}

			// Caso seja novo evento ("1") e já exista registro → erro MS0023
			else if (indRetificacao.equals("1") && existe) {

				String nrRecibo = evento.get()[3]; // NRRECIBO no arquivo

				putError(XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO,
						"Evento rejeitado pois já existe no sistema um evento com mesma chave (" + cnpjDeclarante
								+ "), com número do recibo " + nrRecibo
								+ ". Caso deseje realizar alguma alteração, gere um evento retificador.",
						"MS0023",
						XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO);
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
	
	private void validGIIN(Node giinNode){
		if(giinNode != null) {
			if (!GIIN_VALIDATION_PATTERN.matcher(giinNode.getTextContent()).matches()) {
				putError(XmlContent.TAG_GIIN, 
						"GIIN Inv�lido.", 
						"MS1125", XmlContent.TAG_GIIN);
			}
		}
	}
	
	private void validTpNome(String tpNome) {
		if (!ValidacaoTabelas.codTipoNomeList.contains(tpNome)){
			putError(XmlContent.TAG_TP_NOME, 
					"Tipo de nome inv�lido", 
					"MS2021", XmlContent.TAG_TP_NOME);
		}
	}
	
	@Override
	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		Element element = null;
		String id = null;
		if(validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante, XmlContent.TAG_CNPJ_DECLARANTE);
				validInfoDeclarante(cnpjDeclarante);
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				validIndRetificacao(indRetificacao, cnpjDeclarante);
				validNrRecibo(docSent.getElementsByTagName(XmlContent.TAG_NRRECIBO).item(0), indRetificacao);
				validGIIN(docSent.getElementsByTagName(XmlContent.TAG_GIIN).item(0));
				validCategoriaPatrocinador(docSent.getElementsByTagName(XmlContent.TAG_CATEGORIA_PATROCINADOR).item(0));
				validPaisBr(docSent.getElementsByTagName(XmlContent.TAG_PAIS_RESID));
				validCnpj(docSent.getElementsByTagName(XmlContent.TAG_CNPJ).item(0).getTextContent(), XmlContent.TAG_CNPJ);
				validTpEndereco(docSent.getElementsByTagName(XmlContent.TAG_TP_ENDERECO));
				validPais(docSent.getElementsByTagName(XmlContent.TAG_PAIS));
				Node nodeTpNome = docSent.getElementsByTagName(XmlContent.TAG_TP_NOME).item(0);
				if (nodeTpNome != null) {
					validTpNome(nodeTpNome.getTextContent());
				}
			}
		}
		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_CADASTRO_PATROCINADO, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;
	}

}
