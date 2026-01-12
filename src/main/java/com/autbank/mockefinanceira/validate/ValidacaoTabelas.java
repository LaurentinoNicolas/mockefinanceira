package com.autbank.mockefinanceira.validate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ValidacaoTabelas {

	public static final List<String> codPaisList = new ArrayList<>(Arrays.asList(
			"AD", "AE", "AF", "AG", "AI", "AL", "AM", "AN", "AO", "AQ", "AR", "AS", "AT", "AU", "AW", "AX", "AZ",
			"BA", "BB", "BD", "BE", "BF", "BG", "BH", "BI", "BJ", "BL", "BM", "BN", "BO", "BQ", "BR", "BS", "BT",
			"BV", "BW", "BY", "BZ", "CA", "CC", "CD", "CF", "CG", "CH", "CI", "CK", "CL", "CM", "CN", "CO", "CR",
			"CU", "CV", "CW", "CX", "CY", "CZ", "DE", "DJ", "DK", "DM", "DO", "DZ", "EC", "EE", "EG", "EH", "ER",
			"ES", "ET", "FI", "FJ", "FK", "FM", "FO", "FR", "GA", "GB", "GD", "GE", "GF", "GG", "GH", "GI", "GL",
			"GM", "GN", "GP", "GQ", "GR", "GS", "GT", "GU", "GW", "GY", "HK", "HM", "HN", "HR", "HT", "HU", "ID",
			"IE", "IL", "IM", "IN", "IO", "IQ", "IR", "IS", "IT", "JE", "JM", "JO", "JP", "KE", "KG", "KH", "KI",
			"KM", "KN", "KP", "KR", "KW", "KY", "KZ", "LA", "LB", "LC", "LI", "LK", "LR", "LS", "LT", "LU", "LV",
			"LY", "MA", "MC", "MD", "ME", "MF", "MG", "MH", "MK", "ML", "MM", "MN", "MO", "MP", "MQ", "MR", "MS",
			"MT", "MU", "MV", "MW", "MX", "MY", "MZ", "NA", "NC", "NE", "NF", "NG", "NI", "NL", "NO", "NP", "NR",
			"NU", "NZ", "OM", "PA", "PE", "PF", "PG", "PH", "PK", "PL", "PM", "PN", "PR", "PS", "PT", "PW", "PY",
			"QA", "RE", "RO", "RS", "RU", "RW", "SA", "SB", "SC", "SD", "SE", "SG", "SH", "SI", "SJ", "SK", "SL",
			"SM", "SN", "SO", "SR", "SS", "ST", "SV", "SX", "SY", "SZ", "TC", "TD", "TF", "TG", "TH", "TJ", "TK",
			"TL", "TM", "TN", "TO", "TR", "TT", "TV", "TW", "TZ", "UA", "UG", "UM", "US", "UY", "UZ", "VA", "VC",
			"VE", "VG", "VI", "VN", "VU", "WF", "WS", "YE", "YT", "ZA", "ZM", "ZW"
			));

	public static final List<String> tpEnderecoList = new ArrayList<>(Arrays.asList("OECD301", "OECD302", "OECD303", "OECD304", "OECD305"));

	public static final List<String> codMunList = new ArrayList<>(Arrays.asList(
			"3550308"
			));

	public static final List<String> ufCodibgeList = new ArrayList<>(Arrays.asList(
			"12", "27", "16", "13", "29", "23", "53", "32", "52", "21", "51", "50", "31", "15", "25", "41", "26", "22",
			"33", "24", "43", "11", "14", "42", "35", "28", "17", "99"
			));

	public static final List<String> codTipoNomeList = new ArrayList<>(Arrays.asList(
			"OECD202", "OECD203", "OECD204", "OECD205", "OECD206", "OECD207", "OECD208"
			));
	
	public static final List<String> codTipoNIList = new ArrayList<>(Arrays.asList(
			"1", "2", "3", "4", "5", "6", "7", "99"
			));
	
	public static final List<String> codTipoDeclaradoList = new ArrayList<>(Arrays.asList(
            "FATCA101", "FATCA102", "FATCA103", "FATCA104", "FATCA105",
            "CRS101", "CRS102", "CRS103"
        ));
	
	public static final ArrayList<String> codTiposNome = new ArrayList<>(Arrays.asList("OECD202", "OECD203", 
			"OECD204", "OECD205", "OECD206", "OECD207", "OECD208"));

	public static final ArrayList<String> codTpConta = new ArrayList<>(Arrays.asList("1", "2", 
			"3", "4", "5"));
	
	public static final ArrayList<String> codSubTpConta = new ArrayList<>(Arrays.asList(
            "101", "102", "103", "104", "105", "106", "107", "198", "199", "201",
            "202", "203", "299", "301", "302", "303", "399", "401", "402", "499",
            "599", "601", "602", "603", "604", "605", "606", "607", "608", "609",
            "610", "611", "612", "613", "614", "615", "616", "617", "618", "619",
            "620", "621", "622"
        ));
	
	public static final ArrayList<String> codTpNumConta = new ArrayList<>(Arrays.asList(
            "OECD601", "OECD602", "OECD603", "OECD604", "OECD605"
        ));

	public static final ArrayList<String> codTpRelacaoDeclarado = new ArrayList<>(Arrays.asList("1", "2", 
			"3", "4", "5", "6", "7"));
	
	
	public static final ArrayList<String> codTipos = new ArrayList<>(Arrays.asList(
            "AFN", "ETB", "THB", "PAB", "VEF", "BOB", "GHS", "CRC", "SVC", "NIO", "DKK", "ISK",
            "NOK", "SEK", "CZK", "GMD", "DZD", "KWD", "BHD", "IQD", "JOD", "LYD", "MKD",
            "RSD", "SDG", "TND", "SSP", "SDR", "MAD", "AED", "STD", "AUD", "BSD", "BMD",
            "CAD", "GYD", "NAD", "BBD", "BZD", "BND", "KYD", "SGD", "CLF", "FJD", "HKD",
            "TTD", "XCD", "USD", "JMD", "LRD", "NZD", "SBD", "SRD", "VND", "AMD", "CVE",
            "ANG", "AWG", "HUF", "CDF", "BIF", "KMF", "XAF", "XOF", "XPF", "DJF", "GNF",
            "MGA", "RWF", "CHF", "HTG", "PYG", "UAH", "JPY", "GEL", "ALL", "HNL", "SLL",
            "MDL", "RON", "BGN", "GIP", "EGP", "GBP", "FKP", "LBP", "SHP", "SYP", "SZL",
            "LTL", "LSL", "TMT", "MZN", "ERN", "NGN", "AOA", "TWD", "TRY", "PEN", "BTN",
            "MRO", "TOP", "MOP", "ARS", "CLP", "COP", "CUP", "DOP", "PHP", "MXN", "UYU",
            "BWP", "MWK", "ZMW", "GTQ", "MMK", "PGK", "HRK", "LAK", "ZAR", "CNY", "CNH",
            "QAR", "OMR", "YER", "IRR", "SAR", "KHR", "MYR", "BYR", "RUB", "TJS", "MUR",
            "NPR", "SCR", "LKR", "INR", "IDR", "MVR", "PKR", "ILS", "KGS", "UZS", "BDT",
            "WST", "KZT", "MNT", "VUV", "KRW", "TZS", "KES", "UGX", "SOS", "PLN", "EUR",
            "XAU", "ZWL", "AZN", "BAM", "GWP", "XEU", "KPW", "BRL"
        ));
	
	
	public static final ArrayList<String> codTpPagamento = new ArrayList<>(Arrays.asList(
            "FATCA501", "FATCA502", "FATCA503", "FATCA504", "CRS501", "CRS502", "CRS503", "CRS504", "999"
        ));
	
	
	public static final ArrayList<String> codTpProprietario = new ArrayList<>(Arrays.asList(
			"CRS801", "CRS802", "CRS803", "CRS804", "CRS805", "CRS806", "CRS807",
			"CRS808", "CRS809", "CRS810", "CRS811", "CRS812", "CRS813"
			));
	
	public static final ArrayList<String> codCategoriaPatrocinador = new ArrayList<>(Arrays.asList("FATCA607", "FATCA608", 
			"FATCA609"));
	
	
	public static final ArrayList<String> codTpPrevPriv = new ArrayList<>(Arrays.asList(
            "1", "2", "3", "4", "5", "9"
        ));

	
}
