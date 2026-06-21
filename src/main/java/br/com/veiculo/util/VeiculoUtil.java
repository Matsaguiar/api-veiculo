package br.com.veiculo.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class VeiculoUtil {

    private static final DateTimeFormatter DATA_HORA_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private VeiculoUtil() {
    }

    public static String localDateTimeParaString(LocalDateTime dataHora) {

        if (dataHora == null) {
            return "";
        }

        return dataHora.format(DATA_HORA_FORMATTER);
    }
    
}