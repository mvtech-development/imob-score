package com.imobscore.service;

public final class DocumentValidator {

    private DocumentValidator() {
    }

    public static String onlyDigits(String input) {
        return input == null ? "" : input.replaceAll("\\D", "");
    }

    public static boolean isValidPhoneBr(String phone) {
        String digits = onlyDigits(phone);
        return digits.length() == 11;
    }

    public static boolean isValidCep(String cep) {
        return onlyDigits(cep).length() == 8;
    }

    public static boolean isValidCpf(String cpf) {
        String digits = onlyDigits(cpf);
        if (digits.length() != 11 || allEqual(digits)) {
            return false;
        }

        int d1 = calculateCpfDigit(digits.substring(0, 9), 10);
        int d2 = calculateCpfDigit(digits.substring(0, 9) + d1, 11);

        return digits.equals(digits.substring(0, 9) + d1 + d2);
    }

    public static boolean isValidCnpj(String cnpj) {
        String digits = onlyDigits(cnpj);
        if (digits.length() != 14 || allEqual(digits)) {
            return false;
        }

        int d1 = calculateCnpjDigit(digits.substring(0, 12));
        int d2 = calculateCnpjDigit(digits.substring(0, 12) + d1);

        return digits.equals(digits.substring(0, 12) + d1 + d2);
    }

    private static int calculateCpfDigit(String base, int weightStart) {
        int sum = 0;
        int weight = weightStart;
        for (char c : base.toCharArray()) {
            sum += Character.getNumericValue(c) * weight;
            weight--;
        }
        int mod = 11 - (sum % 11);
        return mod >= 10 ? 0 : mod;
    }

    private static int calculateCnpjDigit(String base) {
        int[] weights = base.length() == 12
                ? new int[]{5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2}
                : new int[]{6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

        int sum = 0;
        for (int i = 0; i < base.length(); i++) {
            sum += Character.getNumericValue(base.charAt(i)) * weights[i];
        }
        int mod = sum % 11;
        return mod < 2 ? 0 : 11 - mod;
    }

    private static boolean allEqual(String digits) {
        char first = digits.charAt(0);
        for (char c : digits.toCharArray()) {
            if (c != first) {
                return false;
            }
        }
        return true;
    }
}
