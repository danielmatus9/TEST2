package com.eventgo.util;

import com.eventgo.model.Evento;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Formatos de presentación: viven fuera del modelo porque son asunto de la vista
public final class Formato {

    private static final Locale CHILE = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", CHILE);

    private Formato() {
    }

    public static String pesos(int monto) {
        return String.format(CHILE, "$%,d", monto);
    }

    public static String fecha(LocalDateTime fecha) {
        return fecha.format(FECHA);
    }

    public static String cupos(Evento evento) {
        if (evento.isRealizado()) {
            return "Finalizado";
        }
        if (evento.isAgotado()) {
            return "Agotado";
        }
        return evento.getCuposDisponibles() + " cupos";
    }
}
