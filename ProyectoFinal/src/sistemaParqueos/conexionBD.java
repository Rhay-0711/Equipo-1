/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemaParqueos;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author User
 */
public class conexionBD {
    String db = "sistema_parqueos";
    String url = "jdbc:mysql://localhost:3306/";
    String user = "root";
    String password = "";
    String driver = "com.mysql.cj.jdbc.Driver";
    Connection cn;
    
    //funcion que crea la conexion y la devuelve, si ya existe una devuelve esa misma
    public Connection conectar() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        
        //evalua si todavia no hay una conexion creada
        if (cn == null) {
            try {
               //carga el driver de mysql
                Class.forName(driver);
                //se conecta a la base de datos usando la url, el nombre de la base, el usuario y la contraseña
                cn = (Connection) DriverManager.getConnection(url + db, user, password);
                //muestra por consola que la conexion funciono
                System.out.println("Estamos conectados con exito.");

            } catch (SQLException | ClassNotFoundException  ex) {
                //si falla muestra el error por consola y lo registra en el log
                System.out.println("Error en la conexion :" + ex);
                Logger.getLogger(conexionBD.class.getName()).log(Level.SEVERE, null, ex);
                //devuelve null para que quien la llame sepa que no se pudo conectar
                return null;
            }
        }
        //devuelve la conexion
        return cn;
    }

    //funcion que cierra la conexion con la base de datos
    public void desconectar() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException{
        try {
            //cierra la conexion
            cn.close();
        } catch (SQLException ex) {
            //si falla al cerrar lo registra en el log
            Logger.getLogger(conexionBD.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
}
