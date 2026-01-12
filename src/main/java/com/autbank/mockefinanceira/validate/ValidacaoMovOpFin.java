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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.regex.Pattern;

public class ValidacaoMovOpFin implements IValidacao{

	private static final Logger logger = LoggerFactory.getLogger(ValidacaoMovOpFin.class);

	HashMap<String, ArrayList<ErroWarningValidacao>> errors;
	HashMap<String, ArrayList<ErroWarningValidacao>> warnings;
	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	private void putError(String tag, String mensagem, String codigo, String localizacao) {	
		ArrayList<ErroWarningValidacao> list = errors.get(tag);
		if (list == null) {
			list = new ArrayList<>(); 
		}
		list.add(new ErroWarningValidacao(codigo, mensagem, localizacao)); 
		errors.put(tag, list);
	}

	private boolean validaVersao(String namespace) {
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS)){
			putError(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA,
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA);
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
		}

		try {
			// Consulta no arquivo — usando o ID inteiro (sem substring)
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoPorIdEEvento(
							id,
							XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA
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


	private void validCnpj(String cnpj) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA, 
					"CNPJ Inv�lido", 
					"MS1002", XmlContent.TAG_CNPJ_DECLARANTE);
		}
	}

	private void validTpNIDeclarado(String tpNI, NodeList nodeTpDeclaradoList, NodeList nodeContaList) {
		if (tpNI.equals("99")) {
			boolean tpNIValid = false;
			if (nodeTpDeclaradoList != null) {
				for (int i = 0; i < nodeTpDeclaradoList.getLength(); i++) {
					if (nodeTpDeclaradoList.item(i).getTextContent().equals("FATCA103")) {
						tpNIValid = true;
						break;
					}
				}
			}
			if (!tpNIValid) {
				putError(XmlContent.TAG_TP_NI, 
						"A op��o Sem NI s� pode ser utilizada para FFI N�o Participante", 
						"MS1129", XmlContent.TAG_TP_NI);
			}
		}else if (tpNI.equals("7")) {
			if (nodeContaList == null || nodeContaList.item(0) == null) {
				putError(XmlContent.TAG_TP_NI, 
						"Identidade Mercosul s� pode ser utilizada nos casos em que o declarado possui apenas opera��es de c�mbio", 
						"MS1128", XmlContent.TAG_TP_NI);
			}
		}else if (!ValidacaoTabelas.codTipoNIList.contains(tpNI)) {
			putError(XmlContent.TAG_TP_NI, 
					"Tipo de N�mero de Identifica��o Inv�lido", 
					"MS2003", XmlContent.TAG_TP_NI);
		}
	}

	private void validPaisEmissaoNIF(String paisEmissaoNif) {
		if (!ValidacaoTabelas.codPaisList.contains(paisEmissaoNif)){
			putError(XmlContent.TAG_PAIS_EMISSAO_NIF, 
					"Pa�s Inv�lido", 
					"MS2004", XmlContent.TAG_PAIS_EMISSAO_NIF);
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

	private void validTpDeclarado(NodeList nodeTpDeclaradoList, NodeList nodeReportavelList, NodeList tpProprietarioNodeList) {
		if (nodeReportavelList != null && nodeReportavelList.getLength() > 0) {
			for (int j = 0; j < nodeReportavelList.getLength(); j++) {
				if (!nodeReportavelList.item(j).getFirstChild().getTextContent().equals("BR") && 
						(nodeTpDeclaradoList == null || nodeTpDeclaradoList.getLength() == 0)) {
					putError(XmlContent.TAG_TP_DECLARADO, 
							"O preenchimento do Tipo do Declarado � obrigat�rio caso exista alguma conta report�vel para qualquer pa�s al�m do Brasil", 
							"MS1035", XmlContent.TAG_TP_DECLARADO);
					break;
				}
			}
		}

		boolean notTpDeclaradoCRS101 = true, hasTpDeclaradoCRS102_CRS103 = false;
		if (nodeTpDeclaradoList != null && nodeTpDeclaradoList.getLength() > 0) {
			for (int i = 0; i < nodeTpDeclaradoList.getLength(); i++) {
				Node tpDeclarado = nodeTpDeclaradoList.item(i);
				if (!ValidacaoTabelas.codTipoDeclaradoList.contains(tpDeclarado.getTextContent())) {
					putError(XmlContent.TAG_TP_DECLARADO, 
							"Tipo de Declarado inv�lido", 
							"MS2012", XmlContent.TAG_TP_DECLARADO);
				}

				if ((tpProprietarioNodeList == null || tpProprietarioNodeList.getLength() == 0) &&
						tpDeclarado.getTextContent().equals("CRS101")) {
					putError(XmlContent.TAG_TP_DECLARADO, 
							"O campo Tipo de Propriet�rio � obrigat�rio quando Tipo de Declarado = CRS101", 
							"MS1179", XmlContent.TAG_TP_DECLARADO);
				}

				if (tpDeclarado.getTextContent().equals("CRS102") || tpDeclarado.getTextContent().equals("CRS103")) {
					hasTpDeclaradoCRS102_CRS103 = true;
				}else if (tpDeclarado.getTextContent().equals("CRS101") ) {
					notTpDeclaradoCRS101 = false;
				}
			}
			if (notTpDeclaradoCRS101 && hasTpDeclaradoCRS102_CRS103 && tpProprietarioNodeList != null && tpProprietarioNodeList.getLength() > 0) {
				putError(XmlContent.TAG_TP_DECLARADO, 
						"O campo Tipo de Propriet�rio deve ser omitido quando Tipo de Declarado = CRS102 ou CRS103 e n�o houver tipo de Declarado=CRS101", 
						"MS1180", XmlContent.TAG_TP_DECLARADO);
			}		 

		}

	}

	private void validTpNome(Node nodeTpNome, String tag) {
		if (nodeTpNome != null && 
				!ValidacaoTabelas.codTiposNome.contains(nodeTpNome.getTextContent())){
			putError(tag, 
					"Tipo de Nome inv�lido", 
					"MS2021", tag);
		}
	}

	private void validNomeOutrosDeclarado(ArrayList<Node> nomeOutrosList, String tpNi) {
		Node nomePFNode = null;
		Node nomePJNode = null;
		if (nomeOutrosList != null && nomeOutrosList.size() > 0) {
			for (int i = 0; i < nomeOutrosList.size(); i++) {
				nomePFNode = null;
				nomePJNode = null;
				NodeList nodeChildList = nomeOutrosList.get(i).getChildNodes();
				for (int j = 0; j < nodeChildList.getLength(); j++) {
					if (nodeChildList.item(j).getNodeName().equals(XmlContent.TAG_NOME_PF)) {
						nomePFNode = nodeChildList.item(j);
					}else if (nodeChildList.item(j).getNodeName().equals(XmlContent.TAG_NOME_PJ)) {
						nomePJNode = nodeChildList.item(j);
					}
				}
			}
			if ((tpNi.equals("1") || tpNi.equals("3") || tpNi.equals("5") || tpNi.equals("7")) &&
					nomePFNode == null || nomePJNode != null) {
				putError(XmlContent.TAG_NOME_OUTROS, 
						"Para declarado pessoa f�sica, caso o grupo NomeOutros tenha sido informado, o grupo nomePF � de preenchimento obrigat�rio e o grupo nomePJ n�o pode ser informado", 
						"MS1176", XmlContent.TAG_NOME_OUTROS);
			}else if ((tpNi.equals("2") || tpNi.equals("4") || tpNi.equals("99")) && nomePFNode != null || nomePJNode == null) {
				putError(XmlContent.TAG_NOME_OUTROS, 
						"Para declarado pessoa jur�dica, caso o grupo NomeOutros tenha sido informado, o grupo nomePJ � de preenchimento obrigat�rio e o grupo nomePF n�o pode ser informado", 
						"MS1177", XmlContent.TAG_NOME_OUTROS);
			}

			for (int j = 0; j < nomePFNode.getChildNodes().getLength(); j++) {
				if (nomePFNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NOME)) {
					if (!ValidacaoTabelas.codTiposNome.contains(nomePFNode.getChildNodes().item(j).getTextContent())){
						putError(XmlContent.TAG_TP_NOME, 
								"Tipo de Nome inv�lido", 
								"MS2021", XmlContent.TAG_TP_NOME);
					}
				}
			}

			for (int j = 0; j < nomePJNode.getChildNodes().getLength(); j++) {
				if (nomePJNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NOME)) {
					if (!ValidacaoTabelas.codTiposNome.contains(nomePJNode.getChildNodes().item(j).getTextContent())){
						putError(XmlContent.TAG_TP_NOME, 
								"Tipo de Nome inv�lido", 
								"MS2021", XmlContent.TAG_TP_NOME);
					}
				}
			}
		}
	}



	private void validateDataNasc(NodeList dataNascNodeList) {       
		try {
			if (dataNascNodeList != null && dataNascNodeList.getLength() > 0) {
				for (int i = 0; i < dataNascNodeList.getLength(); i++) {
					LocalDate date = LocalDate.parse(dataNascNodeList.item(i).getTextContent(), formatter);
					if (!date.isAfter(LocalDate.of(1900, 01, 01)) || !date.isBefore(LocalDate.now())) {
						putError(XmlContent.TAG_DATANASC, 
								"Data inv�lida. A data informada deve ser maior que 01/01/1900 e menor que a data atual", 
								"MS1178", XmlContent.TAG_DATANASC);
					}
				}
			}
		} catch (DateTimeParseException e) {
			logger.error(e.getMessage());
		}
	}

	private void validTpConta(Node tpContaNode) {
		if (tpContaNode != null) {
			if (!ValidacaoTabelas.codTpConta.contains((tpContaNode.getTextContent()))) {
				putError(XmlContent.TAG_TP_CONTA, 
						"Tipo de Conta Inv�lido", 
						"MS2009", XmlContent.TAG_TP_CONTA);
			}
		}
	}

	private void validSubTpConta(Node subTpContaNode, String tpConta) {
		if (subTpContaNode != null) {
			if (!ValidacaoTabelas.codSubTpConta.contains((subTpContaNode.getTextContent()))) {
				putError(XmlContent.TAG_SUB_TP_CONTA, 
						"Subtipo de Conta Inv�lido", 
						"MS2014", XmlContent.TAG_SUB_TP_CONTA);
			}
		}

		if (subTpContaNode != null && tpConta != null) {
			if (!subTpContaNode.getTextContent().substring(0, 1).equals(tpConta)) {
				putError(XmlContent.TAG_SUB_TP_CONTA, 
						"Subtipo de conta incompat�vel com o Tipo de conta informado", 
						"MS1087", XmlContent.TAG_SUB_TP_CONTA);
			}
		}else if (subTpContaNode != null && tpConta == null) {
			putError(XmlContent.TAG_SUB_TP_CONTA, 
					"Subtipo de conta incompat�vel com o Tipo de conta informado", 
					"MS1087", XmlContent.TAG_SUB_TP_CONTA);
		}
	}

	private void validTpNumConta(String tpNumConta) {
		if (tpNumConta != null) {
			if (!ValidacaoTabelas.codTpNumConta.contains((tpNumConta))) {
				putError(XmlContent.TAG_TP_NUM_CONTA, 
						"Tipo de N�mero de Conta inv�lido", 
						"MS2018", XmlContent.TAG_TP_NUM_CONTA);
			}
		}
	} 

	private void validNumConta(String numConta, String tpNumConta) {
		if (tpNumConta != null && tpNumConta.equals("OECD601")) {
			String regex = "^[A-Za-z0-9]{2}[A-Za-z0-9]{0,30}$";
			if (numConta == null || !numConta.matches(regex) || !numConta.startsWith("BR")) {
				putError(XmlContent.TAG_NUM_CONTA, 
						"O n�mero da conta deve ser preenchido de acordo com o formato IBAN (International Bank Account Number)", 
						"MS1041", XmlContent.TAG_NUM_CONTA);
			}
		}
	} 

	private void validTpRelacaoDeclarado(String tpRelacaoDeclarado) {
		if (!ValidacaoTabelas.codTpRelacaoDeclarado.contains((tpRelacaoDeclarado))) {
			putError(XmlContent.TAG_TP_RELACAO_DECLARADO, 
					"Tipo de Rela��o do Declarado inv�lido", 
					"MS2017", XmlContent.TAG_TP_RELACAO_DECLARADO);
		}
	} 

	private void validMoeda(Node nodeMoeda) {
		if (nodeMoeda != null && !ValidacaoTabelas.codTpRelacaoDeclarado.contains((nodeMoeda.getTextContent()))) {
			putError(XmlContent.TAG_MOEDA, 
					"O valor informado no campo dever� existir na Tabela Moedas", 
					"MS1154", XmlContent.TAG_MOEDA);
		}
	} 


	private void validNoTitulares(Node noTitularesNode, Node subTpContaNode) {
		if (noTitularesNode != null && noTitularesNode.getTextContent().equals("0")) {
			putError(XmlContent.TAG_NOTITULARES, 
					"O n�mero de titulares da conta deve ser maior que zero", 
					"MS1070", XmlContent.TAG_NOTITULARES);
		}

		if (subTpContaNode != null) {
			if ((subTpContaNode.getTextContent().equals("101") || subTpContaNode.getTextContent().equals("102")) && noTitularesNode == null) {
				putError(XmlContent.TAG_NOTITULARES, 
						"O n�mero de titulares deve ser informado para Conta Corrente ou Conta Poupan�a", 
						"MS1112", XmlContent.TAG_NOTITULARES);
			}
		}
	}

	private void validGIINIIntermediario(Node niIntermediarioNode, String giin) {
		if (niIntermediarioNode == null || giin == null) {
			putError(XmlContent.TAG_GIIN, 
					"Obrigat�rio informar o GIIN ou o NI do Intermedi�rio", 
					"MS1085", XmlContent.TAG_GIIN);
		}
	}

	private void validNI(Node niNode, String tpNI, ArrayList<Node> numeroNIFNodeList, String tag) {
		if (niNode != null) {
			if (tpNI.equals("1") && !Validador.ehCpfValido(niNode.getTextContent())) {
				putError(tag, 
						"CPF inv�lido", 
						"MS1057", tag);
			}else if (tpNI.equals("2") && !Validador.ehCnpjValido(niNode.getTextContent())) {
				putError(tag, 
						"CNPJ inv�lido", 
						"MS1002", tag);
			}else if (tpNI.equals("3") || tpNI.equals("4")) {
				if (numeroNIFNodeList != null) {
					boolean validNI = false;
					for (int i = 0; i < numeroNIFNodeList.size(); i++) {
						if (numeroNIFNodeList.get(i).getTextContent().equals(niNode.getTextContent())) {
							validNI = true;
							break;
						}
					}
					if (!validNI) {
						putError(tag, 
								"O valor informado para o N�mero de Identifica��o (NI) deve ser igual a um dos N�meros de Identifica��o Fiscal (NIF) informados", 
								"MS1067", tag);
					}
				}
			}else if (tpNI.equals("99")) {
				String regex = "^SEMNI[A-Za-z0-9]{20}$";
				if(niNode.getTextContent().matches(regex)) {
					putError(tag, 
							"O campo deve ser informado com o valor \"SEMNI\" + c�digo de at� 20 caracteres livremente gerado/controlado por parte da entidade declarante para cada FFI N�o participante", 
							"MS1130", tag);
				}
			}
		}

	}

	private void validFundo(Node fundoNode) {
		if (fundoNode != null) {
			NodeList fundoChildList = fundoNode.getChildNodes();
			for(int j = 0; j < fundoChildList.getLength(); j++) {
				if(fundoChildList.item(j).getNodeName().equals(XmlContent.TAG_CNPJ)) {
					validCnpj(fundoChildList.item(j).getTextContent());

				}
			}
		}
	}

	private void validTotCreditoMesmaTit(String totCredMesmaTit, String totCred) {
		if (new BigDecimal(totCredMesmaTit.replace(",", ".")).compareTo(new BigDecimal(totCred.replace(",", "."))) > 0) {
			putError(XmlContent.TAG_TOTCREDITOS_MESMA_TITULARIDADE, 
					"O Total de Cr�ditos da Mesma Titularidade deve ser menor ou igual ao Total de Cr�ditos", 
					"MS1072", XmlContent.TAG_TOTCREDITOS_MESMA_TITULARIDADE);
		} 
	}

	private void validTotDebitoMesmaTit(String totCredMesmaTit, String totCred) {
		if (new BigDecimal(totCredMesmaTit.replace(',', '.')).compareTo(new BigDecimal(totCred.replace(',', '.'))) > 0) {
			putError(XmlContent.TAG_TOTDEBITOS_MESMA_TITULARIDADE, 
					"O Total de D�bitos da Mesma Titularidade deve ser menor ou igual ao Total de D�bitos", 
					"MS1073", XmlContent.TAG_TOTDEBITOS_MESMA_TITULARIDADE);
		} 
	}

	private void validVlrUltDia(Node vlrUltDiaNode, Node dtEncerramentoContaNode, String anoMesCaixa) {
		if (dtEncerramentoContaNode != null && vlrUltDiaNode == null) {
			putError(XmlContent.TAG_VLR_ULT_DIA, 
					"O saldo deve ser informado quando o m�s que est� sendo reportado for igual a 12 (dezembro) ou quando a conta estiver sendo encerrada.", 
					"MS1108", XmlContent.TAG_VLR_ULT_DIA);
		}
		if (anoMesCaixa.substring(4) == "12" && vlrUltDiaNode == null) {
			putError(XmlContent.TAG_VLR_ULT_DIA, 
					"O saldo deve ser informado quando o m�s que est� sendo reportado for igual a 12 (dezembro) ou quando a conta estiver sendo encerrada.", 
					"MS1108", XmlContent.TAG_VLR_ULT_DIA);
		}
	}

	private void validPgtosAcum(NodeList pgtosAcumNodeList) {
		String tpPgto = null, totPgtoAcum = null; 
		if (pgtosAcumNodeList != null && pgtosAcumNodeList.getLength() > 0) {
			for (int i = 0; i < pgtosAcumNodeList.getLength(); i++) {
				NodeList nodeChildList = pgtosAcumNodeList.item(i).getChildNodes();
				for (int j = 0; j < nodeChildList.getLength(); j++) {
					if (nodeChildList.item(j).getNodeName().equals(XmlContent.TAG_TP_PGTO)) {
						tpPgto = nodeChildList.item(j).getTextContent();
						if (!ValidacaoTabelas.codTpPagamento.contains(tpPgto)) {
							putError(XmlContent.TAG_VLR_ULT_DIA, 
									"Tipo de Pagamento Inv�lido", 
									"MS2010", XmlContent.TAG_VLR_ULT_DIA);
						}

					}else if (nodeChildList.item(j).getNodeName().equals(XmlContent.TAG_TOT_PGTOS_ACUM)) {
						totPgtoAcum = nodeChildList.item(j).getTextContent();
					}	
				}
				if (new BigDecimal(totPgtoAcum.replace(',', '.')).compareTo(new BigDecimal(0)) == 0 && tpPgto.equals("999")) {
					putError(XmlContent.TAG_VLR_ULT_DIA, 
							"O tipo de pagamento n�o pode ser igual a 999 (N�o existem pagamentos no per�odo) quando o Total Acumulado de Pagamentos realizados no Ano � diferente de zero.", 
							"MS1039", XmlContent.TAG_VLR_ULT_DIA);
				}	
			}
		}
	}

	private void validFundoInfoConta(Node subTpContaNode, Node fundoNode, String tpConta) {
		if (subTpContaNode != null && (subTpContaNode.getTextContent().equals("301") ||
				subTpContaNode.getTextContent().equals("302") || subTpContaNode.getTextContent().equals("303")) &&
				fundoNode == null) {
			putError(XmlContent.TAG_INFO_CONTA, 
					"O preenchimento da Identifica��o do Fundo � obrigat�rio para contas de investimento.", 
					"MS1036", XmlContent.TAG_INFO_CONTA);
		}
		if (tpConta != null && tpConta.equals("3") &&
				fundoNode != null) {
			putError(XmlContent.TAG_INFO_CONTA, 
					"O Fundo s� deve ser informado para Contas de Investimento.", 
					"MS1126", XmlContent.TAG_INFO_CONTA);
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

	private void validTpProprietario(String tpProprietario) {
		if (!ValidacaoTabelas.codTpProprietario.contains(tpProprietario)) {
			putError(XmlContent.TAG_TP_PROPRIETARIO, 
					"Tipo de Propriet�rio inv�lido.", 
					"MS2016", XmlContent.TAG_TP_PROPRIETARIO);
		}
	}

	private void validProprietarios(NodeList proprietariosNodeList, NodeList contaNodeList) {
		if (proprietariosNodeList != null && proprietariosNodeList.getLength() > 0 
				&& (contaNodeList == null || contaNodeList.getLength() == 0)) {
			putError(XmlContent.TAG_PROPRIETARIOS, 
					"A tag Proprietarios n�o pode ser informada, uma vez que n�o foi informada nenhuma Conta no evento.", 
					"MS1110", XmlContent.TAG_PROPRIETARIOS);
		}

		if (proprietariosNodeList != null) {
			HashSet<String> hashSet = new HashSet<>();
			for (int i = 0; i < proprietariosNodeList.getLength(); i++) {
				String tpNIProprietario = null, niProprietario = null;
				ArrayList<Node> numeroNIFNodeList = new ArrayList<>();
				ArrayList<Node> nifProprietarioNodeList = new ArrayList<>();
				ArrayList<Node> nomeOutrosList = new ArrayList<>();
				ArrayList<Node> reportavelList = new ArrayList<>();
				Node niNode = null;
				if (proprietariosNodeList.item(i) != null && proprietariosNodeList.item(i).getChildNodes() != null) {
					for (int j = 0; j < proprietariosNodeList.item(i).getChildNodes().getLength(); j++) {
						if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NI)) {
							tpNIProprietario = proprietariosNodeList.item(i).getChildNodes().item(j).getTextContent();
							niNode = proprietariosNodeList.item(i).getChildNodes().item(j);
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NIPROPRIETARIO)) {
							niProprietario = proprietariosNodeList.item(i).getChildNodes().item(j).getTextContent();
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NIF)) {
							numeroNIFNodeList.add(proprietariosNodeList.item(i).getChildNodes().item(j));
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_PROPRIETARIO)) {
							validTpProprietario(proprietariosNodeList.item(i).getChildNodes().item(j).getTextContent());
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NIF)) {
							validTpProprietario(proprietariosNodeList.item(i).getChildNodes().item(j).getTextContent());
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NOME)) {
							validTpNome(proprietariosNodeList.item(i).getChildNodes().item(j), XmlContent.TAG_TP_NOME);
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NOME_OUTROS)) {
							nomeOutrosList.add(proprietariosNodeList.item(i).getChildNodes().item(j));
						}else if (proprietariosNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_REPORTAVEL)) {
							reportavelList.add(proprietariosNodeList.item(i).getChildNodes().item(j));
						}

					}
					if (!hashSet.add(tpNIProprietario + niProprietario)) {
						putError(XmlContent.TAG_PROPRIETARIOS, 
								"J� existe outra tag <Proprietarios> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
								"MS1102", XmlContent.TAG_PROPRIETARIOS);
						break;
					}
					validNI(niNode, tpNIProprietario, numeroNIFNodeList, XmlContent.TAG_NIPROPRIETARIO);
					validNIF(nifProprietarioNodeList, tpNIProprietario);
					validNomeOutrosProprietarios(nomeOutrosList);
					validReportavelProprietarios(reportavelList);
				}
			}
		}	
	}

	private void validReportavelProprietarios(ArrayList<Node> reportavelProprietariosList) {
		if (reportavelProprietariosList != null && reportavelProprietariosList.size() > 0) {
			HashSet<String> hashSet = new HashSet<>();
			for (int i = 0; i < reportavelProprietariosList.size(); i++) {
				for (int j = 0; j < reportavelProprietariosList.get(i).getChildNodes().getLength(); j++) {
					if (reportavelProprietariosList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_PAIS)) {
						if(!hashSet.add(reportavelProprietariosList.get(i).getChildNodes().item(j).getTextContent())) {
							putError(XmlContent.TAG_REPORTAVEL, 
									"J� existe outra tag <Reportavel> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
									"MS1102", XmlContent.TAG_REPORTAVEL);
						}
					}
				}
			}

			//		MS1106 - Um propriet�rio s� pode ser report�vel a um pa�s se tiver sido informada ao menos 1 conta report�vel ao mesmo pa�s.
		}
	}


	private void validNomeOutrosProprietarios(ArrayList<Node> nomeOutrosList) {
		Node nomePFNode = null;
		if (nomeOutrosList != null && nomeOutrosList.size() > 0) {
			for (int i = 0; i < nomeOutrosList.size(); i++) {
				nomePFNode = null;
				NodeList nodeChildList = nomeOutrosList.get(i).getChildNodes();
				for (int j = 0; j < nodeChildList.getLength(); j++) {
					if (nodeChildList.item(j).getNodeName().equals(XmlContent.TAG_NOME_PF)) {
						nomePFNode = nodeChildList.item(j);
					}
				}
			}
			for (int j = 0; j < nomePFNode.getChildNodes().getLength(); j++) {
				if (nomePFNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NOME)) {
					if (!ValidacaoTabelas.codTiposNome.contains(nomePFNode.getChildNodes().item(j).getTextContent())){
						putError(XmlContent.TAG_TP_NOME, 
								"Tipo de Nome inv�lido", 
								"MS2021", XmlContent.TAG_TP_NOME);
					}
				}
			}
		}
	}


	private void validIndRetificacao(String indRetificacao, String cnpjDeclarante) {

		try {
			// Consulta no arquivo pela CHAVE exata
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChaveEEvento(
							cnpjDeclarante,
							XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA
					);

			boolean existe = evento.isPresent();

			// Caso de exclusão/retificação e NÃO existe evento anterior
			if (!indRetificacao.equals("1") && !existe) {
				putError(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA,
						"O evento de Exclusão ou Retificação deverá ser do mesmo tipo e se referir ao mesmo objeto (mesma chave: "
								+ cnpjDeclarante + ") do evento a ser excluído/retificado.",
						"MS1006", XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA);
			}

			// Caso indRetificacao = 1 (inclusão) e já existe
			if (indRetificacao.equals("1") && existe) {

				String nrRecibo = evento.get()[3];

				putError(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA,
						"Evento rejeitado pois já existe no sistema um evento com mesma chave ("
								+ cnpjDeclarante + "), com número do recibo " + nrRecibo
								+ ". Caso deseje realizar alguma alteração, gere um evento retificador.",
						"MS0023", XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA);
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}



	private void validAbertura(String anoMesCaixa, String cnpjDeclarante) {

		int year = Integer.parseInt(anoMesCaixa.substring(0, 4));
		int month = Integer.parseInt(anoMesCaixa.substring(4, 6));
		LocalDate date = LocalDate.of(year, month, 1);

		try {

			// Consulta com LIKE — chave começa com (cnpj + yyyymm + ...)
			Optional<String[]> evento =
					FileDatabaseEvento.findEventoAtivoPorChavePrefixo(
							cnpjDeclarante + date.format(formatter),
							XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA
					);

			// Se encontrou abertura → está errado, pois o MS1047 é quando NÃO existe abertura
			if (!evento.isPresent()) {
				putError(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA,
						"Não existe eFinanceira aberta para o período informado no movimento, com abertura de Operações Financeiras.",
						"MS1047", XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA);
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

	private void validNIF(ArrayList<Node> nifNodeList, String tpNI) {
		if ((tpNI.equals("3") || tpNI.equals("4")) 
				&& (nifNodeList == null || nifNodeList.size() == 0)) {		
			putError(XmlContent.TAG_NIF, 
					"Obrigat�rio informar o grupo NIF, se o tipo de identifica��o for igual a NIF Pessoa F�sica ou NIF Pessoa Jur�dica.", 
					"MS1100", XmlContent.TAG_NIF);
		}


		HashSet<String> hashSet = new HashSet<>();
		String numeroNif = null, paisEmissaoNif = null;
		for (int i = 0; i < nifNodeList.size(); i++) {
			for (int j = 0; j < nifNodeList.get(i).getChildNodes().getLength(); j++) {
				if (nifNodeList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NUMERO_NIF)) {
					numeroNif = nifNodeList.get(i).getChildNodes().item(j).getTextContent();
				}else if (nifNodeList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_PAIS_EMISSAO_NIF)) {
					paisEmissaoNif = nifNodeList.get(i).getChildNodes().item(j).getTextContent();
					validPaisEmissaoNIF(paisEmissaoNif);
					if (!hashSet.add(numeroNif + paisEmissaoNif)) {
						putError(XmlContent.TAG_NIF, 
								"J� existe outra tag <NIF> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
								"MS1102", XmlContent.TAG_NIF);
						break;
					}
				}
			}
		}
	}

	private void validPaisDuplicado(Node paisNode, String tag) {
		HashSet<String> hashSet = new HashSet<>();
		if (paisNode != null && paisNode.getChildNodes().getLength() > 0) {
			for (int i = 0; i < paisNode.getChildNodes().getLength(); i++) {
				if (paisNode.getChildNodes().item(i).getNodeName().equals(XmlContent.TAG_PAIS)) {
					if(!hashSet.add(paisNode.getChildNodes().item(i).getTextContent())){
						putError(tag, 
								"J� existe outra tag <" + tag + "> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
								"MS1102", tag);
					}
				}
			}
		}
	}


	private void validAnoMesCaixa(String anoMesCaixa, String cnpjDeclarante) {
		int year = Integer.parseInt(anoMesCaixa.substring(0, 4));
		int month = Integer.parseInt(anoMesCaixa.substring(4, 6));
		LocalDate date = LocalDate.of(year, month, 1);


		try{
			// Busca via Optional
			Optional<String[]> maybeLinhas =
					FileDatabaseEvento.findEventoAtivoPorChavePrefixo(
							cnpjDeclarante,
							XmlContent.TAG_EVENTO_ABERTURA_EFINANCEIRA
					);

			// Se não existe nenhum evento de abertura, então já gera erro (regra MS1043)
			if (maybeLinhas.isEmpty()) {
				putError(
						XmlContent.TAG_ANOMESCAIXA,
						"O mês caixa ou ano caixa/semestre (no caso de evento anual) deve estar " +
								"compreendido no período (data inicial e final) informados na abertura da eFinanceira.",
						"MS1043",
						XmlContent.TAG_ANOMESCAIXA
				);
				return;
			}

			String[]  linhas = maybeLinhas.get();
			boolean found = false;

			for (String linha : linhas) {
				// linha = CHAVE|EVENTO|NRRECIBO|STATUS (depende de como você montou)
				String[] campos = linha.split("\\|");

				// Aqui assumindo que o primeiro campo é a CHAVE
				String chave = campos[0];

				// Datas contidas na chave
				String dateIni = chave.substring(15, 25);
				String dateFin = chave.substring(26);

				LocalDate dtIni = LocalDate.parse(dateIni);
				LocalDate dtFim = LocalDate.parse(dateFin);

				// Verifica se o ano/mês caixa está dentro do período da abertura
				if (!date.isBefore(dtIni) && !date.isAfter(dtFim)) {
					// Está compreendido corretamente
					found = true;
					break;
				}
			}

			// Se NÃO encontrou período válido → erro
			if (!found) {
				putError(
						XmlContent.TAG_ANOMESCAIXA,
						"O mês caixa ou ano caixa/semestre (no caso de evento anual) deve estar " +
								"compreendido no período (data inicial e final) informados na abertura da eFinanceira.",
						"MS1043",
						XmlContent.TAG_ANOMESCAIXA
				);
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}


	private void validMedJudic(ArrayList<Node> medJudicList, Node infoConta) {
		HashSet<String> hashSetMedJud = new HashSet<>();
		String dtConcessao = null;
		int qtdDtCassacao = 0;
		for (int i = 0; i < medJudicList.size(); i++) {
			for (int j = 0; j < medJudicList.get(i).getChildNodes().getLength(); j++) {
				if (medJudicList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NUM_PROC_JUD)) {
					if(!hashSetMedJud.add(medJudicList.get(i).getChildNodes().item(j).getTextContent())) {
						putError(XmlContent.TAG_MEDJUDIC, 
								"J� existe outra tag <" + XmlContent.TAG_MEDJUDIC + "> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
								"MS1102", XmlContent.TAG_MEDJUDIC);
					}
				}else if(medJudicList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_DT_CONCESSAO)) {
					dtConcessao = medJudicList.get(i).getChildNodes().item(j).getTextContent();
				}else if(medJudicList.get(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_DT_CASSACAO)) {
					if (LocalDate.parse(dtConcessao).isAfter(LocalDate.parse(medJudicList.get(i).getChildNodes().item(j).getTextContent()))) {
						putError(XmlContent.TAG_DT_CASSACAO, 
								" A data de Cassa��o da Medida Judicial deve ser maior que a data de Concess�o.", 
								"MS1056", XmlContent.TAG_DT_CASSACAO);
					}
					qtdDtCassacao++;
					dtConcessao = null;
				}
			}
		}
		if (qtdDtCassacao == medJudicList.size() && infoConta == null) {
			putError(XmlContent.TAG_DT_CASSACAO,
					"Obrigat�rio preencher Informa��es da Conta, uma vez que a (s) medida (s) judicial (is) informada (s) foi (ram) cassada (s).", 
					"MS1058", XmlContent.TAG_DT_CASSACAO);
		}
	}


	private void validConta(NodeList contaNodeList) {
		ArrayList<Node> medJudicList = new ArrayList<>();
		Node infoContaNode = null;
		if (contaNodeList != null && contaNodeList.getLength() > 0) {
			for (int i = 0; i < contaNodeList.getLength(); i++) {
				infoContaNode = null;
				medJudicList.clear();
				for (int j = 0; j < contaNodeList.item(i).getChildNodes().getLength(); j++) {
					if (contaNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_MEDJUDIC)) {
						medJudicList.add(contaNodeList.item(i).getChildNodes().item(j));
					}else if (contaNodeList.item(i).getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_INFO_CONTA)) {
						infoContaNode = contaNodeList.item(i).getChildNodes().item(j);
					}
				}
				validMedJudic(medJudicList, infoContaNode);
				validInfoConta(infoContaNode);
			}
		}
	}

	private void validInfoConta(Node infoContaNode) {
		String tpConta = null, tpNumConta = null, numConta = null, tpRelacaoDeclarado = null;
		HashSet<String> hashSetConta = new HashSet<>();
		ArrayList<Node> medJudicList = new ArrayList<>();
		Node subTpContaNode = null, fundoNode = null, reportavelNode = null, intermediarioNode = null, noTitularesNode = null;

		for (int j = 0; j < infoContaNode.getChildNodes().getLength(); j++) {
			if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_CONTA)) {
				tpConta = infoContaNode.getChildNodes().item(j).getTextContent();
				validTpConta(infoContaNode.getChildNodes().item(j));
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NUM_CONTA)) {
				numConta = infoContaNode.getChildNodes().item(j).getTextContent();
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_SUB_TP_CONTA)) {
				subTpContaNode = infoContaNode.getChildNodes().item(j);
				validSubTpConta(subTpContaNode, tpConta);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_FUNDO)) {
				fundoNode = infoContaNode.getChildNodes().item(j);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_REPORTAVEL)) {
				reportavelNode = infoContaNode.getChildNodes().item(j);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NUM_CONTA)){
				tpNumConta = infoContaNode.getChildNodes().item(j).getTextContent();
				validTpNumConta(tpNumConta);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_RELACAO_DECLARADO)){
				tpRelacaoDeclarado = infoContaNode.getChildNodes().item(j).getTextContent();
				validTpRelacaoDeclarado(tpRelacaoDeclarado);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_MOEDA)){
				validMoeda(infoContaNode.getChildNodes().item(j));
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_INTERMEDIARIO)){
				intermediarioNode = infoContaNode.getChildNodes().item(j);
			}else if (infoContaNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NOTITULARES)){
				noTitularesNode = infoContaNode.getChildNodes().item(j);
			}
		}

		if(!hashSetConta.add(tpConta + numConta)) {
			putError(XmlContent.TAG_CONTA, 
					"J� existe outra tag <" + XmlContent.TAG_CONTA + "> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
					"MS1102", XmlContent.TAG_CONTA);
		}
		validMedJudic(medJudicList, infoContaNode);
		validFundoInfoConta(subTpContaNode, fundoNode, tpConta);
		validReportavel(reportavelNode);
		validNumConta(numConta, tpNumConta);
		validIntermediario(intermediarioNode, tpRelacaoDeclarado);
		validNoTitulares(noTitularesNode, subTpContaNode);

	}


	private void validIntermediario(Node intermediarioNode, String tpRelacaoDeclarado) {
		try{
			// Se é intermediado (tpRelacao=4) e não existe tag <Intermediario>
			if (intermediarioNode == null && tpRelacaoDeclarado.equals("4")) {
				putError(
						XmlContent.TAG_INTERMEDIARIO,
						"Obrigatório informar a tag <Intermediario> se o Tipo de Relação do Declarado for Intermediado",
						"MS1071",
						XmlContent.TAG_INTERMEDIARIO
				);
			}

			if (intermediarioNode != null) {
				String giin = null, tpNI = null;
				Node niIntermediarioNode = null;

				// Lendo GIIN, NI e TP_NI
				for (int j = 0; j < intermediarioNode.getChildNodes().getLength(); j++) {
					Node child = intermediarioNode.getChildNodes().item(j);
					String name = child.getNodeName();

					if (name.equals(XmlContent.TAG_GIIN)) {
						giin = child.getTextContent();
					} else if (name.equals(XmlContent.TAG_NIINTERMEDIARIO)) {
						niIntermediarioNode = child;
					} else if (name.equals(XmlContent.TAG_TP_NI)) {
						tpNI = child.getTextContent();
					}
				}

				validGIINIIntermediario(niIntermediarioNode, giin);
				validNI(niIntermediarioNode, tpNI, null, XmlContent.TAG_INTERMEDIARIO);

				// ---------------------------------------------
				// ❗ Consulta já existe — substituindo uso do DB
				// ---------------------------------------------
				Optional<String[]> linhas = FileDatabaseEvento.findEventoAtivo(
						XmlContent.TAG_EVENTO_CADASTRO_INTERMEDIARIO
				);

				if (linhas.isEmpty()) {
					putError(
							XmlContent.TAG_INTERMEDIARIO,
							"Não foi enviado Evento de Cadastro de Intermediários para o Número de Identificação (NI) e/ou GIIN informados.",
							"MS1065",
							XmlContent.TAG_INTERMEDIARIO
					);
				}
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
		}
	}



	private void validReportavel(Node reportavelNode) {
		HashSet<String> hashSet = new HashSet<>();
		for (int j = 0; j < reportavelNode.getChildNodes().getLength(); j++) {
			if (reportavelNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_PAIS)) {
				if(!hashSet.add(reportavelNode.getChildNodes().item(j).getTextContent())) {
					putError(XmlContent.TAG_REPORTAVEL, 
							"J� existe outra tag <" + XmlContent.TAG_REPORTAVEL + "> com mesma chave no evento. N�o pode ser informada mais de uma tag com a mesma chave.", 
							"MS1102", XmlContent.TAG_REPORTAVEL);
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
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA);
			for (int i = 0; i < nodeList.getLength(); i++) {
				element = (Element) nodeList.item(i);
				id = element.getAttribute(XmlContent.ATTRIBUTE_ID);
				validId(id);
				String cnpjDeclarante = docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent();
				validCnpj(cnpjDeclarante);
				String indRetificacao = docSent.getElementsByTagName(XmlContent.TAG_IND_RETIFICACAO).item(0).getTextContent();
				validIndRetificacao(indRetificacao, cnpjDeclarante);
				String anoMesCaixa = docSent.getElementsByTagName(XmlContent.TAG_ANOMESCAIXA).item(0).getTextContent();
				validAbertura(anoMesCaixa, cnpjDeclarante);
				validNrRecibo(docSent.getElementsByTagName(XmlContent.TAG_NR_RECIBO).item(0), indRetificacao);
				String tpNIDeclarado = null;
				ArrayList<Node> nomeOutrosDeclaradoNodeList = new ArrayList<>();
				ArrayList<Node> nifDeclaradoNodeList = new ArrayList<>();
				Node ideDeclaradoNode = docSent.getElementsByTagName(XmlContent.TAG_IDE_DECLARADO).item(0);
				if (ideDeclaradoNode.getChildNodes() != null) {
					for (int j = 0; j < ideDeclaradoNode.getChildNodes().getLength(); j++) {
						if (ideDeclaradoNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NI)) {
							tpNIDeclarado = ideDeclaradoNode.getChildNodes().item(j).getTextContent();
						}else if (ideDeclaradoNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NOME_OUTROS)) {
							nomeOutrosDeclaradoNodeList.add(ideDeclaradoNode.getChildNodes().item(j));
						}else if (ideDeclaradoNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_NIF)) {
							nifDeclaradoNodeList.add(ideDeclaradoNode.getChildNodes().item(j));
						}else if (ideDeclaradoNode.getChildNodes().item(j).getNodeName().equals(XmlContent.TAG_TP_NOME_DECLARADO)) {
							validTpNome(ideDeclaradoNode.getChildNodes().item(j), XmlContent.TAG_TP_NOME_DECLARADO);
						}
					}
					validTpNIDeclarado(tpNIDeclarado, ideDeclaradoNode.getChildNodes(), docSent.getElementsByTagName(XmlContent.TAG_CONTA));

					validTpDeclarado(docSent.getElementsByTagName(XmlContent.TAG_TP_DECLARADO), docSent.getElementsByTagName(XmlContent.TAG_REPORTAVEL),
							docSent.getElementsByTagName(XmlContent.TAG_TP_PROPRIETARIO));
					validNI(docSent.getElementsByTagName(XmlContent.TAG_NI_DECLARADO).item(0), tpNIDeclarado, 
							nifDeclaradoNodeList, XmlContent.TAG_NI_DECLARADO);

					validNIF(nifDeclaradoNodeList, tpNIDeclarado);
					validNomeOutrosDeclarado(nomeOutrosDeclaradoNodeList, tpNIDeclarado);
				}

				validateDataNasc(docSent.getElementsByTagName(XmlContent.TAG_DATANASC));
				validPais(docSent.getElementsByTagName(XmlContent.TAG_PAIS));
				validTpEndereco(docSent.getElementsByTagName(XmlContent.TAG_TP_ENDERECO));
				validPaisDuplicado(docSent.getElementsByTagName(XmlContent.TAG_PAIS_RESID).item(0), XmlContent.TAG_PAIS_RESID);
				validPaisDuplicado(docSent.getElementsByTagName(XmlContent.TAG_PAIS_NACIONALIDADE).item(0), XmlContent.TAG_PAIS_NACIONALIDADE);
				validProprietarios(docSent.getElementsByTagName(XmlContent.TAG_PROPRIETARIOS),
						docSent.getElementsByTagName(XmlContent.TAG_CONTA));
				validConta(docSent.getElementsByTagName(XmlContent.TAG_CONTA));
				validAnoMesCaixa(anoMesCaixa, cnpjDeclarante);
				Node fundoNode = docSent.getElementsByTagName(XmlContent.TAG_FUNDO).item(0);
				validFundo(fundoNode);
				validTotCreditoMesmaTit(docSent.getElementsByTagName(XmlContent.TAG_TOTCREDITOS_MESMA_TITULARIDADE).item(0).getTextContent(),
						docSent.getElementsByTagName(XmlContent.TAG_TOTCREDITOS).item(0).getTextContent());
				validTotDebitoMesmaTit(docSent.getElementsByTagName(XmlContent.TAG_TOTDEBITOS_MESMA_TITULARIDADE).item(0).getTextContent(),
						docSent.getElementsByTagName(XmlContent.TAG_TOTDEBITOS).item(0).getTextContent());
				validVlrUltDia(docSent.getElementsByTagName(XmlContent.TAG_VLR_ULT_DIA).item(0), 
						docSent.getElementsByTagName(XmlContent.TAG_DT_ENCERRAMENTO_CONTA).item(0),
						anoMesCaixa);
				validPgtosAcum(docSent.getElementsByTagName(XmlContent.TAG_PGTOS_ACUM));
			}
		}

		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		String nrRecibo = ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		if (id != null && errors.size() == 0) {
			ValidacaoGeral.storeEachEventDatabaseInMemory(element, id, XmlContent.TAG_EVENTO_MOVIMENTO_OPERACAO_FINANCEIRA, nrRecibo);
		}
		return errors.size() > 0 || warnings.size() > 0;

	}

}
