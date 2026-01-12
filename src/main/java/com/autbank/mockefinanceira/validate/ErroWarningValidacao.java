package com.autbank.mockefinanceira.validate;

public class ErroWarningValidacao {

	private String mensagem;
	private String codigo;
	private String localizacao;
	
	public ErroWarningValidacao(String codigo, String mensagem, String localizacao) {
		this.mensagem = mensagem;
		this.codigo = codigo;
		this.localizacao = localizacao;
	}
	
	public String getMensagem() {
		return mensagem;
	}
	
	public String getCodigo() {
		return codigo;
	}
	
	public String getLocalizacao() {
		return localizacao;
	}
}
