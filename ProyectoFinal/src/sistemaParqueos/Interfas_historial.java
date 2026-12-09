/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package sistemaParqueos;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author josed
 */
public class Interfas_historial extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Interfas_historial.class.getName());

    /**
     * Creates new form Interfas_historial
     */
    private void cargarDesdeBD() {
        DefaultTableModel modelo = (DefaultTableModel) tbHistorial.getModel();
        modelo.setRowCount(0); // limpia la tabla

        //consulta que trae los datos de la vista del historial, ordenados del mas reciente al mas antiguo
        String sql = "SELECT codigo, nombre, telefono, monto, "
                + "DATE_FORMAT(fecha, '%Y-%m-%d %H:%i') AS fecha, estado "
                + "FROM vista_historial ORDER BY fecha DESC";

        try {
            //crea la conexion con la base de datos
            conexionBD conexion = new conexionBD();
            Connection con = conexion.conectar();

            //evalua si la conexion fallo
            if (con == null) {
                JOptionPane.showMessageDialog(this, "No se pudo conectar a la base de datos.");
                return;
            }

            //ejecuta la consulta y agrega una fila a la tabla por cada registro
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getDouble("monto"),
                        rs.getString("fecha"),
                        rs.getString("estado")
                    });
                }
            }
        } catch (SQLException | ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            //si algo falla muestra el error por pantalla
            JOptionPane.showMessageDialog(this, "Error de base de datos:\n" + e.getMessage());
        }
    }

    //constructor, arma la interfaz, carga el historial y deja lista la busqueda
    public Interfas_historial() {
        initComponents();
        aplicarDiseno();
        //oculta el mensaje de "no encontrado" hasta que se necesite
        lblIconNotFound.setVisible(false);
        lblNotFound.setVisible(false);
        //llena la tabla con los datos de la base de datos
        cargarDesdeBD();

        txtBuscarHistorial.setToolTipText("Buscar por código, nombre o teléfono");

        configurarBusqueda();
        //actualiza el texto que muestra cuantos registros hay
        actualizarConteo();
    }

    //ordenador de filas de la tabla, es el que permite filtrar
    private TableRowSorter<DefaultTableModel> sorter;

    //conecta el campo de busqueda con la tabla para filtrar los registros
    private void configurarBusqueda() {
        //toma el modelo de la tabla y le asigna el sorter
        DefaultTableModel modelo = (DefaultTableModel) tbHistorial.getModel();
        sorter = new TableRowSorter<>(modelo);
        tbHistorial.setRowSorter(sorter);

        // Filtra mientras el usuario escribe
        txtBuscarHistorial.getDocument().addDocumentListener(new DocumentListener() {
            //se ejecuta al escribir texto
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            //se ejecuta al borrar texto
            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            //se ejecuta si cambia el formato del texto
            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });
    }

    private void filtrar() {
        String texto = txtBuscarHistorial.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null); // sin texto: muestra todo
        } else {
            // (?i) = ignora mayúsculas/minúsculas
            // Pattern.quote evita que símbolos como "-" o "(" se interpreten como regex
            // Columnas: 0 = Codigo, 1 = Nombre, 2 = Telefono
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 0, 1, 2));
        }
        boolean sinResultados = !texto.isEmpty() && tbHistorial.getRowCount() == 0;
        lblIconNotFound.setVisible(sinResultados);
        lblNotFound.setVisible(sinResultados);
        actualizarConteo();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbHistorial = new javax.swing.JTable();
        txtBuscarHistorial = new javax.swing.JTextField();
        lblNotFound = new javax.swing.JLabel();
        lblIconNotFound = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        BtInicio_Historial = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        btnLimpiar = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("ParkiaÓ");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel6.setBackground(new java.awt.Color(0, 153, 153));
        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 102, 102));
        jLabel6.setText("Historial");

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icons8-car-50.png"))); // NOI18N

        tbHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Nombre", "Telefono", "Monto", "Fecha", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tbHistorial);

        txtBuscarHistorial.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        txtBuscarHistorial.addActionListener(this::txtBuscarHistorialActionPerformed);

        lblNotFound.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNotFound.setForeground(java.awt.Color.red);
        lblNotFound.setText("No se encontro usuario");

        lblIconNotFound.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/usuario-no-encontrado-48.png"))); // NOI18N
        lblIconNotFound.setText("jLabel3");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 786, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(txtBuscarHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 562, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(206, 206, 206)
                        .addComponent(lblIconNotFound, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(lblNotFound, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel6)
                    .addComponent(jLabel8))
                .addGap(26, 26, 26)
                .addComponent(txtBuscarHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNotFound, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblIconNotFound, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 395, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        txtBuscarHistorial.getAccessibleContext().setAccessibleDescription("Busqueda");

        jPanel2.setBackground(new java.awt.Color(0, 102, 102));

        BtInicio_Historial.setBackground(new java.awt.Color(0, 102, 102));
        BtInicio_Historial.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        BtInicio_Historial.setForeground(new java.awt.Color(255, 255, 255));
        BtInicio_Historial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icons8-home-48.png"))); // NOI18N
        BtInicio_Historial.setToolTipText("");
        BtInicio_Historial.setBorder(null);
        BtInicio_Historial.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                BtInicio_HistorialMouseClicked(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Inicio");

        btnLimpiar.setBackground(new java.awt.Color(0, 102, 102));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icons8-synchronize-48.png"))); // NOI18N
        btnLimpiar.setToolTipText("");
        btnLimpiar.setBorder(null);
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("limpiar");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(85, 85, 85))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(BtInicio_Historial)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel5))
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(btnLimpiar)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGap(54, 54, 54)
                            .addComponent(jLabel7))))
                .addContainerGap(75, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addComponent(jLabel2)
                .addGap(144, 144, 144)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnLimpiar)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(13, 13, 13)))
                .addGap(62, 62, 62)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(BtInicio_Historial)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(11, 11, 11)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    //BOTONES
    private void BtInicio_HistorialMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_BtInicio_HistorialMouseClicked
        // TODO add your handling code here:

        generarTicketGUI inicio = new generarTicketGUI();
        inicio.setLocationRelativeTo(null);
        inicio.setVisible(true);
        this.dispose();

    }//GEN-LAST:event_BtInicio_HistorialMouseClicked

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        //Vaciar el txt de busqueda
        txtBuscarHistorial.setText("");
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void txtBuscarHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarHistorialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarHistorialActionPerformed

    // ======================================================================
    // DISENO VISUAL (se aplica por codigo despues de initComponents).
    // Reutiliza los mismos componentes y eventos; solo cambia como se ven y donde estan.
    // ======================================================================
    private Estilo.Insignia lblConteo;

    private void aplicarDiseno() {
        setTitle("ParkiaÓ - Historial");

        javax.swing.JPanel raiz = new javax.swing.JPanel(new java.awt.BorderLayout());
        raiz.setBackground(Estilo.FONDO);
        raiz.add(Estilo.barraLateral(BtInicio_Historial), java.awt.BorderLayout.WEST);

        javax.swing.JPanel principal = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        principal.setOpaque(false);
        principal.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 18, 24));

        //titulo, subtitulo y contador de registros
        javax.swing.JLabel titulo = new javax.swing.JLabel("Historial");
        titulo.setFont(Estilo.fuente(java.awt.Font.BOLD, 30));
        titulo.setForeground(Estilo.PRIMARIO);
        javax.swing.JLabel subtitulo = new javax.swing.JLabel("Busca por c\u00f3digo, nombre o tel\u00e9fono");
        subtitulo.setFont(Estilo.fuente(java.awt.Font.PLAIN, 13));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);
        javax.swing.JPanel textos = new javax.swing.JPanel();
        textos.setOpaque(false);
        textos.setLayout(new javax.swing.BoxLayout(textos, javax.swing.BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(subtitulo);

        lblConteo = new Estilo.Insignia(" ", Estilo.PRIMARIO_CLARO, Estilo.PRIMARIO);
        lblConteo.setFont(Estilo.fuente(java.awt.Font.BOLD, 13));
        javax.swing.JPanel contConteo = new javax.swing.JPanel(new java.awt.GridBagLayout());
        contConteo.setOpaque(false);
        contConteo.add(lblConteo);

        javax.swing.JPanel cabecera = new javax.swing.JPanel(new java.awt.BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(textos, java.awt.BorderLayout.WEST);
        cabecera.add(contConteo, java.awt.BorderLayout.EAST);

        //barra de busqueda: lupa, campo y boton limpiar
        txtBuscarHistorial.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        txtBuscarHistorial.setFont(Estilo.fuente(java.awt.Font.PLAIN, 16));
        txtBuscarHistorial.setForeground(Estilo.TEXTO);
        txtBuscarHistorial.setOpaque(false);
        txtBuscarHistorial.setCaretColor(Estilo.PRIMARIO);

        Estilo.boton(btnLimpiar, Estilo.PRIMARIO_CLARO, new java.awt.Color(200, 230, 228), Estilo.PRIMARIO, 12);
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setIcon(Estilo.icono("icons8-synchronize-24.png", Estilo.PRIMARIO, 20));
        btnLimpiar.setFont(Estilo.fuente(java.awt.Font.BOLD, 13));
        btnLimpiar.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));

        Estilo.Tarjeta barraBusqueda = new Estilo.Tarjeta(java.awt.Color.WHITE, 16, 4);
        barraBusqueda.setLayout(new java.awt.BorderLayout(6, 0));
        barraBusqueda.add(new javax.swing.JLabel(Estilo.icono("icons8-search-24.png", Estilo.PRIMARIO, 22)), java.awt.BorderLayout.WEST);
        barraBusqueda.add(txtBuscarHistorial, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel contLimpiar = new javax.swing.JPanel(new java.awt.GridBagLayout());
        contLimpiar.setOpaque(false);
        contLimpiar.add(btnLimpiar);
        barraBusqueda.add(contLimpiar, java.awt.BorderLayout.EAST);

        //aviso cuando la busqueda no encuentra nada (se muestra y oculta como antes)
        lblNotFound.setFont(Estilo.fuente(java.awt.Font.BOLD, 14));
        lblNotFound.setForeground(Estilo.ROJO);
        javax.swing.JPanel aviso = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        aviso.setOpaque(false);
        aviso.add(lblIconNotFound);
        aviso.add(lblNotFound);

        javax.swing.JPanel arriba = new javax.swing.JPanel();
        arriba.setOpaque(false);
        arriba.setLayout(new javax.swing.BoxLayout(arriba, javax.swing.BoxLayout.Y_AXIS));
        cabecera.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        barraBusqueda.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        aviso.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        arriba.add(cabecera);
        arriba.add(javax.swing.Box.createVerticalStrut(12));
        arriba.add(barraBusqueda);
        arriba.add(aviso);

        //tabla dentro de una tarjeta
        Estilo.tabla(tbHistorial, 3, 5);
        int[] anchos = {90, 220, 170, 130, 190, 130};
        for (int i = 0; i < anchos.length && i < tbHistorial.getColumnCount(); i++) {
            tbHistorial.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        jScrollPane2.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        jScrollPane2.getViewport().setBackground(java.awt.Color.WHITE);
        jScrollPane2.setOpaque(false);
        Estilo.scroll(jScrollPane2);
        jScrollPane2.getViewport().setOpaque(true);
        jScrollPane2.setCorner(javax.swing.JScrollPane.UPPER_RIGHT_CORNER, esquinaCabecera());

        Estilo.Tarjeta tarjetaTabla = new Estilo.Tarjeta(java.awt.Color.WHITE, 16, 0);
        tarjetaTabla.setLayout(new java.awt.BorderLayout());
        tarjetaTabla.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        principal.add(arriba, java.awt.BorderLayout.NORTH);
        principal.add(tarjetaTabla, java.awt.BorderLayout.CENTER);
        raiz.add(principal, java.awt.BorderLayout.CENTER);
        raiz.setPreferredSize(new java.awt.Dimension(1120, 700));

        setContentPane(raiz);
        setMinimumSize(new java.awt.Dimension(900, 560));
        pack();
    }

    //rellena con el color del encabezado la esquina que deja la barra de desplazamiento
    private javax.swing.JComponent esquinaCabecera() {
        javax.swing.JPanel esquina = new javax.swing.JPanel();
        esquina.setBackground(Estilo.PRIMARIO);
        return esquina;
    }

    //texto del contador: registros visibles frente al total cargado
    private void actualizarConteo() {
        //si la etiqueta todavia no existe no hace nada
        if (lblConteo == null) {
            return;
        }
        //total de filas del modelo y filas que se ven despues de filtrar
        int total = tbHistorial.getModel().getRowCount();
        int visibles = tbHistorial.getRowCount();
        //si se ven todas muestra el total, si no muestra cuantas se ven de cuantas hay
        lblConteo.setText(visibles == total
                ? total + (total == 1 ? " registro" : " registros")
                : "Mostrando " + visibles + " de " + total);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Interfas_historial().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtInicio_Historial;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblIconNotFound;
    private javax.swing.JLabel lblNotFound;
    private javax.swing.JTable tbHistorial;
    private javax.swing.JTextField txtBuscarHistorial;
    // End of variables declaration//GEN-END:variables
}
