package cr.ulatina.dockflow.servicio;

import cr.ulatina.dockflow.modelo.Vehiculo;
import cr.ulatina.dockflow.servicio.dto.CampoVehiculo;
import cr.ulatina.dockflow.servicio.dto.ErrorCampo;
import cr.ulatina.dockflow.servicio.dto.SolicitudRegistro;
import java.time.LocalTime;
import java.util.Locale;

/** Validación interna de texto crudo según contrato 4.1; O(L) en longitud de entrada. */
final class ValidadorVehiculo {
    private ValidadorVehiculo() { }

    static ErrorCampo[] validar(SolicitudRegistro s) {
        String[] valores = {s.placa(), s.transportista(), s.mercancia(), s.horaLlegada(), s.muelle()};
        CampoVehiculo[] campos = CampoVehiculo.values();
        ErrorCampo[] errores = new ErrorCampo[campos.length];
        int n = 0;
        for (int i = 0; i < campos.length; i++) {
            String mensaje = validarCampo(campos[i], valores[i]);
            if (mensaje != null) errores[n++] = new ErrorCampo(campos[i], mensaje);
        }
        ErrorCampo[] salida = new ErrorCampo[n];
        for (int i = 0; i < n; i++) salida[i] = errores[i];
        return salida;
    }

    /** null significa campo válido; no elimina controles antes de inspeccionarlos. */
    static String validarCampo(CampoVehiculo campo, String crudo) {
        String sujeto = switch (campo) {
            case PLACA -> "La placa";
            case TRANSPORTISTA -> "El transportista";
            case MERCANCIA -> "La mercancía";
            case HORA_LLEGADA -> "La hora de llegada";
            case MUELLE -> "El muelle";
        };
        String obligatorio = sujeto + (campo == CampoVehiculo.TRANSPORTISTA || campo == CampoVehiculo.MUELLE
                ? " es obligatorio." : " es obligatoria.");
        if (crudo == null) return obligatorio;
        if (caracteresInvalidos(crudo)) return sujeto + " contiene caracteres inválidos.";
        if (crudo.isBlank() || crudo.codePoints().allMatch(cp -> Character.isWhitespace(cp) || Character.isSpaceChar(cp))) {
            return obligatorio;
        }
        String valor = crudo.trim();
        return switch (campo) {
            case PLACA -> {
                if (valor.length() < 3 || valor.length() > 11) yield "La placa debe tener entre 3 y 11 caracteres.";
                yield ascii(valor) && normalizarClave(valor).matches("[A-Z0-9]{1,4}-[A-Z0-9]{1,6}")
                        ? null : "Formato de placa inválido.";
            }
            case TRANSPORTISTA -> valor.length() >= 2 && valor.length() <= 40
                    ? null : "El transportista debe tener entre 2 y 40 caracteres.";
            case MERCANCIA -> valor.length() >= 2 && valor.length() <= 40
                    ? null : "La mercancía debe tener entre 2 y 40 caracteres.";
            case HORA_LLEGADA -> horaValida(valor) ? null : "Use una hora válida en formato HH:mm.";
            case MUELLE -> ascii(valor) && valor.matches("[Mm]-[0-9]{2}") ? null : "Use un muelle con formato M-00.";
        };
    }

    private static boolean caracteresInvalidos(String s) {
        for (int i = 0; i < s.length();) {
            char ch = s.charAt(i);
            if (Character.isHighSurrogate(ch)) {
                if (i + 1 >= s.length() || !Character.isLowSurrogate(s.charAt(i + 1))) return true;
            } else if (Character.isLowSurrogate(ch)) return true;
            int cp = s.codePointAt(i);
            if (Character.isISOControl(cp) || Character.getType(cp) == Character.FORMAT) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    private static boolean ascii(String s) {
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) > 127) return false;
        return true;
    }

    private static boolean horaValida(String s) {
        if (!s.matches("[0-9]{2}:[0-9]{2}")) return false;
        return Integer.parseInt(s.substring(0, 2)) < 24 && Integer.parseInt(s.substring(3)) < 60;
    }

    static String normalizarClave(String s) { return s.trim().toUpperCase(Locale.ROOT); }

    /** Precondición: los cinco campos ya fueron validados. */
    static Vehiculo construir(SolicitudRegistro s) {
        String hora = s.horaLlegada().trim();
        return new Vehiculo(normalizarClave(s.placa()), s.transportista().trim(), s.mercancia().trim(),
                LocalTime.of(Integer.parseInt(hora.substring(0, 2)), Integer.parseInt(hora.substring(3))),
                normalizarClave(s.muelle()));
    }
}
