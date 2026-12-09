package sistemaParqueos;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Representa un espacio de estacionamiento tal como esta en la tabla
 * parqueos: su codigo (por ejemplo "A12") y si esta disponible.
 *
 * Es una clase de datos simple, sin logica de base de datos ni de pantalla.
 */
public class Parqueo implements Comparable<Parqueo> {

    //separa un codigo como "A12" en letras ("A") y numero (12)
    private static final Pattern FORMATO_CODIGO = Pattern.compile("^([A-Za-z]+)(\\d+)$");

    private final String codigo;
    private final boolean disponible;

    public Parqueo(String codigo, boolean disponible) {
        this.codigo = codigo == null ? "" : codigo.trim();
        this.disponible = disponible;
    }

    public String getCodigo() {
        return codigo;
    }

    public boolean isDisponible() {
        return disponible;
    }

    //devuelve la zona del parqueo, o sea las letras del codigo ("A" en "A12")
    //si el codigo no tiene el formato esperado devuelve "Otros"
    public String getZona() {
        Matcher m = FORMATO_CODIGO.matcher(codigo);
        return m.matches() ? m.group(1).toUpperCase() : "Otros";
    }

    //devuelve el numero del codigo (12 en "A12"), o -1 si no tiene el formato esperado
    private int getNumero() {
        Matcher m = FORMATO_CODIGO.matcher(codigo);
        return m.matches() ? Integer.parseInt(m.group(2)) : -1;
    }

    //ordena por zona (A, B, C...) y luego por numero (A1, A2... A10), no alfabeticamente
    @Override
    public int compareTo(Parqueo otro) {
        int porZona = getZona().compareTo(otro.getZona());
        if (porZona != 0) {
            return porZona;
        }
        int porNumero = Integer.compare(getNumero(), otro.getNumero());
        return porNumero != 0 ? porNumero : codigo.compareTo(otro.codigo);
    }

    //permite saber si la lista de parqueos cambio desde la ultima consulta
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Parqueo)) {
            return false;
        }
        Parqueo otro = (Parqueo) o;
        return disponible == otro.disponible && codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo, disponible);
    }
}
