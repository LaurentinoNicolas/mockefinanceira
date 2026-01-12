package com.autbank.mockefinanceira.controller;

import com.autbank.mockefinanceira.exception.EFMockNotFoundException;
import com.autbank.mockefinanceira.service.ConsultarLoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;


@RestController
@RequestMapping("/consulta")
public class ConsultarLoteController {

    @Autowired
    private ConsultarLoteService service;

    /*@GetMapping(value = "/lotes/{numeroProtocolo}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> consultarRetorno(@PathVariable String numeroProtocolo) {

        String xml = service.buscarRetorno(numeroProtocolo);

        if (xml == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("<erro>Retorno não encontrado para o protocolo " + numeroProtocolo + "</erro>");
        }

        return ResponseEntity.ok(xml);
    }*/

    @GetMapping(value = "/lotes/{numeroProtocolo}", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> getConsultaLotes(@PathVariable String numeroProtocolo) {

        try {
            String xmlResponse = ConsultarLoteService.consultarLoteAssincrono(numeroProtocolo);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_XML)
                    .body(xmlResponse);

        } catch (IOException e) {
            return ResponseEntity
                    .unprocessableEntity() // HTTP 422
                    .body("");

        } catch (EFMockNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND) // 404
                    .body(e.getMessage());
        }
    }

}
