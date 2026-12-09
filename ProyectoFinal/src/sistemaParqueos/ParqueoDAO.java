package sistemaParqueos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lee los parqueos de la tabla parqueos. Solo consulta, nunca modifica datos:
 * los cambios de disponibilidad los hacen los modulos de ticket y salida.
 *
 * Reutiliza conexionBD y mantiene UNA sola conexion abierta mientras la
 * pantalla esta en uso, para no abrir una conexion nueva en cada actualizacion.
 */
public class ParqueoDAO {

    //solo lee las dos columnas que usa generarTicketGUI (codigo y disponibilidad)
    private static final String SQL_TODOS = "SELECT codigo, disponibilidad FROM parqueos";

    private conexionBD conexion = new conexionBD();

    //devuelve todos los parqueos ordenados por zona y numero (A1, A2... B1, B2...)
    //lanza SQLException si no se puede conectar o la consulta falla
    public List<Parqueo> obtenerTodos() throws SQLException {
        try {
            Connection cn = conexion.conectar();

            //conexionBD devuelve null cuando no logra conectarse
            if (cn == null) {
                throw new SQLException("No se pudo conectar a la base de datos.");
            }

            List<Parqueo> parqueos = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(SQL_TODOS); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    parqueos.add(new Parqueo(rs.getString("codigo"), rs.getBoolean("disponibilidad")));
                }
            }
            Collections.sort(parqueos);
            return parqueos;

        } catch (SQLException ex) {
            //si la conexion guardada quedo danada la descarta, asi el proximo intento abre una nueva
            reiniciarConexion();
            throw ex;
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {
            throw new SQLException("No se pudo cargar el driver de MySQL: " + ex.getMessage(), ex);
        }
    }

    //cierra la conexion, se llama cuando se cierra la pantalla
    public void cerrar() {
        try {
            conexion.desconectar();
        } catch (Exception ex) {
            //si nunca llego a conectar no hay nada que cerrar
        }
    }

    private void reiniciarConexion() {
        cerrar();
        conexion = new conexionBD();
    }
}
