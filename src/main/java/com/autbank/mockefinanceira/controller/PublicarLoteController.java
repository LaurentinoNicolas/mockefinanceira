package com.autbank.mockefinanceira.controller;

import com.autbank.mockefinanceira.exception.NotFoundException;
import com.autbank.mockefinanceira.service.PublicarLoteService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recepcao")
public class PublicarLoteController {

    private final PublicarLoteService service;
    private static final Logger logger = LoggerFactory.getLogger(PublicarLoteController.class);

    public PublicarLoteController(PublicarLoteService service) {
        this.service = service;
    }

    @PostMapping(value = "/lotes/criptoGzip", consumes = "application/xml")
    public ResponseEntity<String> postLotesCriptoGzip(@RequestBody String body,
                                                      HttpServletRequest request) throws NotFoundException {
        //String xmlGzip = GzipUtil.extrairLoteDescompactado(body);
        String xml = "";
        try {
            xml = PublicarLoteService.processarLoteCripto(body);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        return ResponseEntity.ok()
                .body(xml);
    }
}
