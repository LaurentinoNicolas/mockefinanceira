package com.autbank.mockefinanceira.validate;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public interface IValidacao {

	public boolean validar(Document docResponse, Document docSent, Element evento, String namespaceURI);
}
