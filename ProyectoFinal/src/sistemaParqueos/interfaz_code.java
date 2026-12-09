/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sistemaParqueos;

/**
 *
 * @author josed
 */
public class interfaz_code {

    //metodo principal, crea la ventana de tickets y la muestra
    public static void main(String[] args) {
        //crea la interfaz y la hace visible
        generarTicketGUI interfaz = new generarTicketGUI();
        interfaz.setVisible(true);
        //ajusta el tamano a los componentes y la centra en la pantalla
        interfaz.pack();
        interfaz.setLocationRelativeTo(null);

    }

}
