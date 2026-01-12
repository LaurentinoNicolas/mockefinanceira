package com.autbank.mockefinanceira.validate;


import com.autbank.mockefinanceira.util.ResponseUtil;
import com.autbank.mockefinanceira.util.Schemas;
import com.autbank.mockefinanceira.util.Validador;
import com.autbank.mockefinanceira.util.XmlContent;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Pattern;

public class ValidacaoExclusaoEfinanceira implements IValidacao{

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
		if (!namespace.equals(Schemas.NAMESPACE_EVENTO_EXCLUSAO_EFINANCEIRA)){
			putError(XmlContent.TAG_EVENTO_EXCLUSAO_EFINANCEIRA,
					"Vers�o do leiaute do evento n�o � reconhecida pelo sistema ou foi substitu�da. Utilize a �ltima vers�o dispon�vel para o tipo de evento", 
					"MS1018", XmlContent.TAG_EVENTO_EXCLUSAO_EFINANCEIRA);
			return false;
		}
		return true;
	}

	private void validId(String id) {
		String pattern = "^ID\\d{18}$";
		if(!Pattern.matches(pattern, id)) {
			putError(XmlContent.TAG_EVENTO_EXCLUSAO_EFINANCEIRA, 
					"O id deve conter 20 caracteres, sendo eles: \"ID\" + N�mero sequencial com 18 posi��es.", 
					"MS1066", XmlContent.TAG_EVENTO_EXCLUSAO_EFINANCEIRA);
		}
	}
	
	private void validCnpj(String cnpj, String tag) {
		if (!Validador.ehCnpjValido(cnpj)) {
			putError(tag, 
					"CNPJ inv�lido", 
					"MS1002", tag);
		}
	}
	
	@Override
	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI) {
		errors = new HashMap<>();
		warnings = new HashMap<>();
		if(validaVersao(namespaceURI)) {
			NodeList nodeList = docSent.getElementsByTagName(XmlContent.TAG_EVENTO_EXCLUSAO_EFINANCEIRA);
			for (int i = 0; i < nodeList.getLength(); i++) {
				Element element = (Element) nodeList.item(i);
				validId(element.getAttribute(XmlContent.ATTRIBUTE_ID));
				validCnpj(docSent.getElementsByTagName(XmlContent.TAG_CNPJ_DECLARANTE).item(0).getTextContent(), XmlContent.TAG_CNPJ_DECLARANTE);
			}
		}
		if (errors.size() > 0 || warnings.size() > 0) {
			ValidacaoGeral.addOccurrence(docResponse, errors, warnings, evento.getAttribute("id") + "/");
		}
		ResponseUtil.createXmlRetornoEvento(docResponse, evento, errors, warnings, namespaceURI);
		return errors.size() > 0 || warnings.size() > 0;
	}

}
