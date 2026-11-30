package inmobiliaria.nucleo.util;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
/**
 * Utilidades de fechas compartidas por todos los modulos.
 *
 * Responsable: Integrante 1 - Francia Ramos Johan Mitziu
 */


public class Fechas {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static LocalDate fechaSimulada;

    public static LocalDate hoy() {
        return fechaSimulada == null ? LocalDate.now() : fechaSimulada;
    }

    public static void adelantarDias(int dias) {
        if (Boolean.getBoolean("inmobiliaria.debug") && dias > 0) {
            fechaSimulada = hoy().plusDays(dias);
        }
    }

    public static String convertirAString(LocalDate fecha) {
        if (fecha == null) {
            return "";
        }
        return fecha.format(FORMATO);
    }

    public static LocalDate convertirALocalDate(String fechaStr) {
        if (fechaStr == null || fechaStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(fechaStr.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean esPosterior(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            return false;
        }
        return fechaFin.isAfter(fechaInicio);
    }

    public static long calcularDiasDiferencia(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(fechaInicio, fechaFin);
    }
}
