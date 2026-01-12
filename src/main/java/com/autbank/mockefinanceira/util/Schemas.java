package com.autbank.mockefinanceira.util;

import java.util.HashMap;
import java.util.Map;

public class Schemas {
	
	public static final String SCHEMA_ENVIA_LOTE_CRIPTO = "envioLoteCriptografado-v1_2_0.xsd";
	public static final String SCHEMA_RETORNO_LOTE_EVENTOS_ASSINCRONO = "schemas/retornoLoteEventosAssincrono-v1_0_0.xsd";
	
	public static final String SCHEMA_EVENTO_CADASTRO_DECLARANTE_1_3_0 = "schemas/evtCadDeclarante-v1_3_0.xsd";
	public static final String SCHEMA_EVENTO_ABERTURA_EFINANCEIRA_1_2_1 = "schemas/evtAberturaeFinanceira-v1_2_1.xsd";
	public static final String SCHEMA_EVENTO_CADASTRO_INTERMEDIARIO_1_2_0 = "schemas/evtCadIntermediario-v1_2_0.xsd";
	public static final String SCHEMA_EVENTO_CADASTRO_PATROCINADO_1_2_0 = "schemas/evtCadPatrocinado-v1_2_0.xsd";
	public static final String SCHEMA_EVENTO_EXCLUSAO_1_2_0 = "schemas/evtExclusao-v1_2_0.xsd";
	public static final String SCHEMA_EVENTO_EXCLUSAO_EFINANCEIRA_1_2_0 = "schemas/evtExclusaoeFinanceira-v1_2_0.xsd";
	public static final String SCHEMA_EVENTO_FECHAMENTO_EFINANCEIRA_1_2_2 = "schemas/evtFechamentoeFinanceira-v1_2_2.xsd";
	public static final String SCHEMA_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS_1_2_1 = "schemas/evtMovOpFin-v1_2_1.xsd";
	public static final String SCHEMA_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS_ANUAL_1_2_2 = "schemas/evtMovOpFinAnual-v1_2_2.xsd";
	public static final String SCHEMA_EVENTO_MOVIMENTO_PREVIDENCIA_PRIVADA_1_2_5 = "schemas/evtMovPP-v1_2_5.xsd";
	public static final String SCHEMA_EVENTO_REPASSE_ABERTURA_1_0_0 = "schemas/evtRepasseAbertura-v1_0_0.xsd";
	public static final String SCHEMA_EVENTO_REPASSE_FECHAMENTO_1_0_0 = "schemas/evtRepasseFechamento-v1_0_0.xsd";
	public static final String SCHEMA_EVENTO_REPASSE_MOVIMENTO_1_0_0 = "schemas/evtRepasseMovimento-v1_0_0.xsd";
	public static final String SCHEMA_EVENTO_RERCT_1_2_0 = "schemas/evtRERCT-v1_2_0.xsd";
	
	public static final String TIPO_EVENTO_CADASTRO_DECLARANTE = "001";
	public static final String TIPO_EVENTO_ABERTURA = "002";
	public static final String TIPO_EVENTO_MOVIMENTO_OPERACAOES_FINANCEIRAS = "003";
	public static final String TIPO_EVENTO_PREVIDENCIA_PRIVADA = "004";
	public static final String TIPO_EVENTO_FECHAMENTO = "005";
	public static final String TIPO_EVENTO_EXCLUSAO_ENVIADO_INDEVIDAMENTE = "006";
	public static final String TIPO_EVENTO_CADASTRO_INTERMEDIARIO = "007";
	public static final String TIPO_EVENTO_CADASTRO_PATROCINADO = "008";
	public static final String TIPO_EVENTO_EXCLUSAO_EFINANCEIRA = "009";
	public static final String TIPO_EVENTO_RERCT = "010";
	public static final String TIPO_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS_ANUAL = "011";
	
	
	public static final String NAMESPACE_EVENTO_REPASSE_MOVIMENTO = "http://www.eFinanceira.gov.br/schemas/evtRepasseMovimento/v1_0_0";
	public static final String NAMESPACE_EVENTO_CADASTRO_DECLARANTE = "http://www.eFinanceira.gov.br/schemas/evtCadDeclarante/v1_3_0";
	public static final String NAMESPACE_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS = "http://www.eFinanceira.gov.br/schemas/evtMovOpFin/v1_2_1";
	public static final String NAMESPACE_EVENTO_ABERTURA_EFINANCEIRA = "http://www.eFinanceira.gov.br/schemas/evtAberturaeFinanceira/v1_2_1";
	public static final String NAMESPACE_EVENTO_CADASTRO_INTERMEDIARIO = "http://www.eFinanceira.gov.br/schemas/evtCadIntermediario/v1_2_0";
	public static final String NAMESPACE_EVENTO_CADASTRO_PATROCINADO = "http://www.eFinanceira.gov.br/schemas/evtCadPatrocinado/v1_2_0";
	public static final String NAMESPACE_EVENTO_FECHAMENTO_EFINANCEIRA = "http://www.eFinanceira.gov.br/schemas/evtFechamentoeFinanceira/v1_2_2";
	public static final String NAMESPACE_EVENTO_EXCLUSAO = "http://www.eFinanceira.gov.br/schemas/evtExclusao/v1_2_0";
	public static final String NAMESPACE_EVENTO_EXCLUSAO_EFINANCEIRA = "http://www.eFinanceira.gov.br/schemas/evtExclusaoeFinanceira/v1_2_0";
	
	
	public static final HashMap<String, String> namespaceToTipoEvento = new HashMap<>(); 
	static { 
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_CADASTRO_DECLARANTE, TIPO_EVENTO_CADASTRO_DECLARANTE);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS, TIPO_EVENTO_MOVIMENTO_OPERACAOES_FINANCEIRAS);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_ABERTURA_EFINANCEIRA, TIPO_EVENTO_ABERTURA);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_CADASTRO_INTERMEDIARIO, TIPO_EVENTO_CADASTRO_INTERMEDIARIO);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_CADASTRO_PATROCINADO, TIPO_EVENTO_CADASTRO_PATROCINADO);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_FECHAMENTO_EFINANCEIRA, TIPO_EVENTO_FECHAMENTO);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_EXCLUSAO, TIPO_EVENTO_EXCLUSAO_ENVIADO_INDEVIDAMENTE);
		namespaceToTipoEvento.put(NAMESPACE_EVENTO_EXCLUSAO_EFINANCEIRA, TIPO_EVENTO_EXCLUSAO_EFINANCEIRA);
	}

	public static final Map<String, String> namespaceToSchemaMap = new HashMap<>();
	static { 
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_REPASSE_MOVIMENTO, SCHEMA_EVENTO_REPASSE_MOVIMENTO_1_0_0);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_CADASTRO_DECLARANTE, SCHEMA_EVENTO_CADASTRO_DECLARANTE_1_3_0);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS, SCHEMA_EVENTO_MOVIMENTO_OPERACOES_FINANCEIRAS_1_2_1);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_ABERTURA_EFINANCEIRA, SCHEMA_EVENTO_ABERTURA_EFINANCEIRA_1_2_1);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_CADASTRO_INTERMEDIARIO, SCHEMA_EVENTO_CADASTRO_INTERMEDIARIO_1_2_0);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_CADASTRO_PATROCINADO, SCHEMA_EVENTO_CADASTRO_PATROCINADO_1_2_0);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_FECHAMENTO_EFINANCEIRA, SCHEMA_EVENTO_FECHAMENTO_EFINANCEIRA_1_2_2);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_EXCLUSAO, SCHEMA_EVENTO_EXCLUSAO_1_2_0);
		namespaceToSchemaMap.put(NAMESPACE_EVENTO_EXCLUSAO_EFINANCEIRA, SCHEMA_EVENTO_EXCLUSAO_EFINANCEIRA_1_2_0);
	}

}
