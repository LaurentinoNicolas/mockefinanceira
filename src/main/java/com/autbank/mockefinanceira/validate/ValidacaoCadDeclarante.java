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
import java.util.HashSet;
import java.util.Optional;
import java.util.regex.Pattern;

public class ValidacaoCadDeclarante implements IValidacao {

	private static final Logger logger = LoggerFactory.getLogger(ValidacaoCadDeclarante.class);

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
					FileDatabaseEvento.findEventoPorIdEEvento(id, XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE);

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

	private void validCnpj(String cnpj) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(XmlContent.TAG_CNPJ_DECLARANTE, 
					"CNPJ Inv�lido", 
					"MS1002", XmlContent.TAG_CNPJ_DECLARANTE);
		}
	}

	private void validCodPais(String codPais) {
		if (!ValidacaoTabelas.codPaisList.contains(codPais)){
			putError(XmlContent.TAG_PAIS, 
					"Pa�s Inv�lido", 
					"MS2004", XmlContent.TAG_PAIS);
		}
	}

	private void validCodPaisEmissao(Node codPais) {
		if (codPais != null) {
			if (!ValidacaoTabelas.codPaisList.contains(codPais.getTextContent())){
				putError(XmlContent.TAG_PAIS_EMISSAO, 
						"Pa�s Inv�lido", 
						"MS2004", XmlContent.TAG_PAIS_EMISSAO);
			}
		}
	}

	private void validTpEndereco(String tpEndereco) {
		if (!ValidacaoTabelas.tpEnderecoList.contains(tpEndereco)) {
			putError(XmlContent.TAG_TP_ENDERECO, 
					"Tipo de endere�o inv�lido", 
					"MS2022", XmlContent.TAG_TP_ENDERECO);
		}
	}

	private void validMunicipio(String municipio) {
		if (!ValidacaoTabelas.codMunList.contains(municipio)) {
			putError(XmlContent.TAG_MUNICIPIO, 
					"Munic�pio inv�lido", 
					"MS2002", XmlContent.TAG_MUNICIPIO);
		}
	}

	private void validUF(String uf, String municipio) {
		if (!ValidacaoTabelas.ufCodibgeList.contains(uf)) {
			putError(XmlContent.TAG_UF, 
					"UF inv�lida", 
					"MS2013", XmlContent.TAG_UF);
		}
		if (!municipio.substring(0, 2).equals(uf)) {
			putError(XmlContent.TAG_UF, 
					"Munic�pio n�o pertence � UF informada", 
					"MS1061", XmlContent.TAG_UF);
		}

	} 

	private boolean validaVersao(String namespace) {
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_CADASTRO_DECLARANTE)){
			putError(XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE, 
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE);
			return false;
		}
		return true;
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
	
	private void validTpNome(String tpNome) {
		if (!ValidacaoTabelas.codTipoNomeList.contains(tpNome)){
			putError(XmlContent.TAG_TP_NOME, 
					"Tipo de nome inv�lido", 
					"MS2021", XmlContent.TAG_TP_NOME);
		}
	}

	private void validPaisBr(Node paisResid) {
		NodeList paisList = paisResid.getChildNodes();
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
			putError(XmlContent.TAG_PAIS, 
					"O campo deve conter pelo menos um registro preenchido com BR", 
					"MS1173", XmlContent.TAG_PAIS);
		}
	}


	private void validIndRetificacao(String indRetificacao, String cnpjDeclarante) {

		try {
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(
							cnpjDeclarante,
							XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE
					);

			// --- Caso 1: NÃO é retificação, então TEM QUE EXISTIR ---
			if (!indRetificacao.equals("1") && evento.isEmpty()) {
				putError(XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006", XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE);

				putError(XmlContent.TAG_NR_RECIBO,
						"Não foi localizado um evento ativo para o recibo de entrega informado ou o evento não tem o mesmo tipo/identificação.",
						"MS1004", XmlContent.TAG_NR_RECIBO);
			}

			// --- Caso 2: É retificação, então NÃO pode existir outro ativo ---
			else if (indRetificacao.equals("1") && evento.isPresent()) {

				String nrRecibo = evento.get()[3]; // NRRECIBO no arquivo

				putError(XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE,
						"Evento rejeitado pois já existe no sistema um evento com mesma chave (" + cnpjDeclarante
								+ ") , com número do recibo " + nrRecibo + ". Caso deseje realizar alguma alteração, gere um evento retificador.",
						"MS0023", XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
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
	
	
	private void validCategoriaDeclarante(Node categoriaDeclaranteNode){
		if (categoriaDeclaranteNode != null && !categoriaDeclaranteNode.getTextContent().equals("FATCA602")) {
			putError(XmlContent.TAG_CATEGORIA_DECLARANTE, 
					"Categoria de Declarante inv�lido.", 
					"MS2019", XmlContent.TAG_CATEGORIA_DECLARANTE);
		}		
	}

	private void validNIIF(NodeList niifNodeList) {
		if (niifNodeList != null) {
			HashSet<String> seenValues = new HashSet<>();
			for (int i = 0; i < niifNodeList.getLength(); i++) {
				Node node = niifNodeList.item(i);
				if (!seenValues.add(node.getTextContent())) {
					putError(XmlContent.TAG_NUMERO_NIF, 
							"J� existe outra tag <NumeroNIF> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
							"MS1102", XmlContent.TAG_NUMERO_NIF);
				}
			}
		}
	}


	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		String id = null;
		Element element = null;
		if (validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				Node nrReciboNode = docSent.getElementsByTagName(XmlContent.TAG_NR_RECIBO).item(0);
				validNrRecibo(nrReciboNode, indRetificacao);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante);
				validIndRetificacao(indRetificacao, cnpjDeclarante);
				validGIIN(docSent.getElementsByTagName(XmlContent.TAG_GIIN).item(0));
				validNIIF(docSent.getElementsByTagName(XmlContent.TAG_NUMERO_NIF));
				validCategoriaDeclarante(docSent.getElementsByTagName(XmlContent.TAG_CATEGORIA_DECLARANTE).item(0));
				validCodPaisEmissao(docSent.getElementsByTagName(XmlContent.TAG_PAIS_EMISSAO).item(0));
				validMunicipio(docSent.getElementsByTagName(XmlContent.TAG_MUNICIPIO).item(0).getTextContent());
				validUF(docSent.getElementsByTagName(XmlContent.TAG_UF).item(0).getTextContent(), docSent.getElementsByTagName(XmlContent.TAG_MUNICIPIO).item(0).getTextContent());

				NodeList nodePaisList = docSent.getElementsByTagName(XmlContent.TAG_PAIS);
				for(int j=0; j < nodePaisList.getLength(); j++) {
					validCodPais(nodePaisList.item(j).getTextContent());
				}

				NodeList nodeTpEnderecoList = docSent.getElementsByTagName(XmlContent.TAG_TP_ENDERECO);
				for(int j=0; j < nodeTpEnderecoList.getLength(); j++) {
					validTpEndereco(nodeTpEnderecoList.item(j).getTextContent());
				}

				Node nodeTpNome = docSent.getElementsByTagName(XmlContent.TAG_TP_NOME).item(0);
				if (nodeTpNome != null) {
					validTpNome(nodeTpNome.getTextContent());
				}

				Node paisResid = docSent.getElementsByTagName(XmlContent.TAG_PAIS_RESID).item(0);
				validPaisBr(paisResid);
			}
		}
		
		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_CADASTRO_DECLARANTE, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;
	}

}
