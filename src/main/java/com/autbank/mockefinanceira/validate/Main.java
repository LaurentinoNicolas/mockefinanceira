package com.autbank.mockefinanceira.validate;

import java.util.regex.Pattern;

public class Main {
    public static boolean validateId(String idString) {
        String pattern = "^ID\\d{18}$";
        return Pattern.matches(pattern, idString);
    }

    public static void main(String[] args) {
        String idString = "ID12345678012345678";
        System.out.println(validateId(idString));  // Output: true
    }
}
