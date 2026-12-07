package com.eva3.backend.validation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Valida un RUN chileno sin puntos ni guion (7 a 9 caracteres, ej: 19011022K).
 * Un valor nulo o vacío es válido aquí: para exigirlo se combina con @NotBlank.
 */
public class RunValidator implements ConstraintValidator<RunValido, String> {

    private static final Pattern FORMATO = Pattern.compile("^(\\d{6,8})([0-9K])$");

    @Override
    public boolean isValid(String run, ConstraintValidatorContext context) {
        if (run == null || run.isBlank()) {
            return true;
        }
        Matcher m = FORMATO.matcher(run.trim().toUpperCase());
        if (!m.matches()) {
            return false;
        }
        return calcularDv(m.group(1)).equals(m.group(2));
    }

    static String calcularDv(String cuerpo) {
        int suma = 0;
        int multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11)
            return "0";
        if (resto == 10)
            return "K";
        return String.valueOf(resto);
    }
}