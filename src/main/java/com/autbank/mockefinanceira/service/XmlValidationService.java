package com.autbank.mockefinanceira.service;

import com.autbank.mockefinanceira.exception.XmlValidationException;
import org.springframework.stereotype.Service;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.StringReader;

@Service
public class XmlValidationService {

    public void validar(String xml) {
        try {
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

            Schema schema = schemaFactory.newSchema(
                    new File("schemas/efinanceira.xsd")
            );

            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new StringReader(xml)));

        } catch (Exception e) {
            throw new XmlValidationException("XML inválido: " + e.getMessage());
        }
    }
}

