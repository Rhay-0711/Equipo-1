package sistemaParqueos;

import java.util.List;

/**
 * Calcula cuantos parqueos hay en total, cuantos estan disponibles y cuantos
 * ocupados, a partir de la lista real leida de la base de datos.
 */
public final class ResumenParqueos {

    //cantidad total de parqueos, cuantos estan libres y cuantos ocupados
    private final int total;
    private final int disponibles;
    private final int ocupados;

    //constructor privado
    private ResumenParqueos(int total, int disponibles) {
        this.total = total;
        this.disponibles = disponibles;
        this.ocupados = total - disponibles;
    }

    //cuenta los parqueos de la lista, una lista vacia da todo en cero
    public static ResumenParqueos de(List<Parqueo> parqueos) {
        //contador de parqueos libres
        int disponibles = 0;
        //recorre la lista y suma uno por cada parqueo disponible
        for (Parqueo p : parqueos) {
            if (p.isDisponible()) {
                disponibles++;
            }
        }
        //el total es el tamano de la lista
        return new ResumenParqueos(parqueos.size(), disponibles);
    }

    //devuelve el total de parqueos
    public int getTotal() {
        return total;
    }

    //devuelve cuantos parqueos estan libres
    public int getDisponibles() {
        return disponibles;
    }

    //devuelve cuantos parqueos estan ocupados
    public int getOcupados() {
        return ocupados;
    }
}
