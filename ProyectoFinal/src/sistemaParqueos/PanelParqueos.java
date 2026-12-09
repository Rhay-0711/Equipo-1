package sistemaParqueos;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Panel que muestra todos los parqueos de la base de datos: cada espacio es un
 * recuadro verde (disponible) o rojo (ocupado), con leyenda y contadores.
 *
 * Se actualiza solo cada INTERVALO_ACTUALIZACION_MS y tambien con el boton
 * "Actualizar". Las consultas se hacen en un hilo aparte para que la pantalla
 * no se congele si la base de datos tarda en responder.
 *
 * Uso: crear el panel, agregarlo a la ventana y llamar a iniciar(). Al cerrar
 * la ventana llamar a detener().
 */
public class PanelParqueos extends JPanel {

    //cada cuantos milisegundos se consulta la base de datos
    private static final int INTERVALO_ACTUALIZACION_MS = 3000;

    //tamanos de cada recuadro, separacion entre ellos y columnas iniciales
    private static final int ANCHO_CELDA = 78;
    private static final int ALTO_CELDA = 60;
    private static final int SEPARACION = 8;
    private static final int COLUMNAS_INICIALES = 10;

    //colores: el verde claro es el mismo que ya usaba la pantalla de parqueos
    private static final Color VERDE_FONDO = new Color(200, 242, 214);
    private static final Color VERDE_BORDE = new Color(30, 150, 80);
    private static final Color ROJO_FONDO = new Color(255, 205, 205);
    private static final Color ROJO_BORDE = new Color(200, 50, 50);
    private static final Color COLOR_TITULO = new Color(0, 102, 102);

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("hh:mm:ss a");

    private final ParqueoDAO dao;
    private final Timer temporizador;

    private final ContenedorZonas contenedorZonas = new ContenedorZonas();
    private final JScrollPane scroll = new JScrollPane(contenedorZonas);
    private final JLabel lblTotal = crearIndicador();
    private final JLabel lblDisponibles = crearIndicador();
    private final JLabel lblOcupados = crearIndicador();
    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnActualizar = new JButton("Actualizar");

    //zonas que se estan mostrando, se guardan para poder cambiar sus columnas al redimensionar
    private final List<JPanel> panelesZona = new ArrayList<>();

    //ultima lista mostrada, sirve para no redibujar todo si no cambio nada
    private List<Parqueo> ultimaLista = null;
    private String horaUltimaActualizacion = "";
    private boolean consultando = false;
    private boolean activo = false;

    public PanelParqueos() {
        this(new ParqueoDAO());
    }

    //este constructor permite darle otro ParqueoDAO, por ejemplo para pruebas
    public PanelParqueos(ParqueoDAO dao) {
        this.dao = dao;
        this.temporizador = new Timer(INTERVALO_ACTUALIZACION_MS, e -> actualizarAhora());

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());
        add(crearPanelOpciones(), BorderLayout.WEST);

        JPanel principal = new JPanel(new BorderLayout(0, 8));
        principal.setOpaque(false);
        principal.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 18));
        principal.add(crearBarraSuperior(), BorderLayout.NORTH);

        Estilo.scroll(scroll);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        principal.add(scroll, BorderLayout.CENTER);

        lblEstado.setFont(Estilo.fuente(Font.PLAIN, 12));
        lblEstado.setForeground(Estilo.TEXTO_SUAVE);
        principal.add(lblEstado, BorderLayout.SOUTH);
        add(principal, BorderLayout.CENTER);

        //cuando cambia el tamano de la ventana se recalculan las columnas
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ajustarColumnas();
            }
        });

        mostrarMensajeCentral("Cargando parqueos...");
        actualizarIndicadores(null);
    }

    // ---------------------------------------------------------------
    // Control del panel
    // ---------------------------------------------------------------
    //hace la primera consulta y arranca la actualizacion automatica
    public void iniciar() {
        activo = true;
        temporizador.start();
        actualizarAhora();
    }

    //detiene la actualizacion automatica y cierra la conexion, se llama al cerrar la pantalla
    public void detener() {
        activo = false;
        temporizador.stop();
        dao.cerrar();
    }

    //consulta la base de datos en un hilo aparte y luego muestra el resultado
    //si todavia hay una consulta en curso no lanza otra
    public void actualizarAhora() {
        if (consultando || !activo) {
            return;
        }
        consultando = true;
        btnActualizar.setEnabled(false);

        new SwingWorker<List<Parqueo>, Void>() {
            @Override
            protected List<Parqueo> doInBackground() throws SQLException {
                return dao.obtenerTodos();
            }

            @Override
            protected void done() {
                consultando = false;
                btnActualizar.setEnabled(true);

                //si la pantalla ya se cerro se ignora el resultado
                if (!activo) {
                    return;
                }
                try {
                    mostrarParqueos(get());
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    mostrarError(causa.getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    // ---------------------------------------------------------------
    // Mostrar datos
    // ---------------------------------------------------------------
    //dibuja los parqueos recibidos y actualiza los contadores
    //solo redibuja los recuadros si algo cambio respecto a la ultima vez
    void mostrarParqueos(List<Parqueo> parqueos) {
        horaUltimaActualizacion = LocalTime.now().format(FORMATO_HORA);
        actualizarIndicadores(ResumenParqueos.de(parqueos));

        lblEstado.setForeground(Estilo.TEXTO_SUAVE);
        lblEstado.setText("Ultima actualizacion: " + horaUltimaActualizacion);

        if (parqueos.equals(ultimaLista)) {
            return;
        }
        ultimaLista = new ArrayList<>(parqueos);

        if (parqueos.isEmpty()) {
            mostrarMensajeCentral("No hay parqueos registrados.");
            return;
        }

        //agrupa por zona (A, B, C...) manteniendo el orden en que vienen
        Map<String, List<Parqueo>> porZona = new LinkedHashMap<>();
        for (Parqueo p : parqueos) {
            porZona.computeIfAbsent(p.getZona(), z -> new ArrayList<>()).add(p);
        }

        contenedorZonas.removeAll();
        panelesZona.clear();
        for (Map.Entry<String, List<Parqueo>> zona : porZona.entrySet()) {
            //crearPanelZona guarda la cuadricula de la zona en panelesZona
            contenedorZonas.add(crearPanelZona(zona.getKey(), zona.getValue()));
            contenedorZonas.add(Box.createVerticalStrut(4));
        }
        ajustarColumnas();
        contenedorZonas.revalidate();
        contenedorZonas.repaint();
    }

    //avisa que fallo la consulta, si ya habia datos los deja en pantalla
    void mostrarError(String detalle) {
        String texto = "No se pudo actualizar (" + (detalle == null ? "error desconocido" : detalle) + ").";
        if (ultimaLista == null) {
            //nunca se pudo cargar nada
            mostrarMensajeCentral("No se pudo cargar los parqueos. Verifica la conexion con la base de datos.");
            actualizarIndicadores(null);
            lblEstado.setText(texto + " Reintentando...");
        } else {
            lblEstado.setText(texto + " Se muestran los datos de las " + horaUltimaActualizacion + ".");
        }
        lblEstado.setForeground(ROJO_BORDE);
    }

    private void mostrarMensajeCentral(String mensaje) {
        JLabel lbl = new JLabel(mensaje, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Estilo.TEXTO_SUAVE);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));

        contenedorZonas.removeAll();
        panelesZona.clear();
        contenedorZonas.add(lbl);
        contenedorZonas.revalidate();
        contenedorZonas.repaint();

        //obliga a que la proxima vez que lleguen datos se redibujen
        ultimaLista = null;
    }

    //muestra total, disponibles y ocupados; con null muestra guiones
    private void actualizarIndicadores(ResumenParqueos resumen) {
        lblTotal.setText("Total: " + (resumen == null ? "-" : resumen.getTotal()));
        lblDisponibles.setText("Disponibles: " + (resumen == null ? "-" : resumen.getDisponibles()));
        lblOcupados.setText("Ocupados: " + (resumen == null ? "-" : resumen.getOcupados()));
    }

    // ---------------------------------------------------------------
    // Construccion de componentes
    // ---------------------------------------------------------------
    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel();
        barra.setOpaque(false);
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));

        //fila del titulo con el boton Actualizar a la derecha
        JLabel titulo = new JLabel("Parqueos");
        titulo.setFont(Estilo.fuente(Font.BOLD, 30));
        titulo.setForeground(Estilo.PRIMARIO);
        JLabel subtitulo = new JLabel("Estado de los parqueos en tiempo real");
        subtitulo.setFont(Estilo.fuente(Font.PLAIN, 13));
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(subtitulo);

        Estilo.boton(btnActualizar, Estilo.PRIMARIO, Estilo.PRIMARIO_OSCURO, Color.WHITE, 14);
        btnActualizar.setText("Actualizar");
        btnActualizar.setIcon(Estilo.icono("icons8-refresh-24.png", Color.WHITE, 20));
        btnActualizar.setFont(Estilo.fuente(Font.BOLD, 13));
        btnActualizar.addActionListener(e -> actualizarAhora());

        JPanel filaTitulo = new JPanel(new BorderLayout());
        filaTitulo.setOpaque(false);
        filaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaTitulo.add(textos, BorderLayout.WEST);
        JPanel contenedorBoton = new JPanel(new java.awt.GridBagLayout());
        contenedorBoton.setOpaque(false);
        contenedorBoton.add(btnActualizar);
        filaTitulo.add(contenedorBoton, BorderLayout.EAST);

        //fila de los tres contadores (cada uno con su color)
        JPanel filaContadores = new JPanel(new GridLayout(1, 3, 6, 0));
        filaContadores.setOpaque(false);
        filaContadores.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaContadores.add(crearTarjetaContador(lblTotal, Estilo.PRIMARIO));
        filaContadores.add(crearTarjetaContador(lblDisponibles, VERDE_BORDE));
        filaContadores.add(crearTarjetaContador(lblOcupados, ROJO_BORDE));
        filaContadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        //leyenda de colores
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leyenda.setOpaque(false);
        leyenda.setAlignmentX(Component.LEFT_ALIGNMENT);
        leyenda.add(crearCuadroLeyenda(VERDE_FONDO, VERDE_BORDE));
        leyenda.add(crearTextoLeyenda("Disponible"));
        leyenda.add(Box.createHorizontalStrut(10));
        leyenda.add(crearCuadroLeyenda(ROJO_FONDO, ROJO_BORDE));
        leyenda.add(crearTextoLeyenda("Ocupado"));

        barra.add(filaTitulo);
        barra.add(Box.createVerticalStrut(8));
        barra.add(filaContadores);
        barra.add(Box.createVerticalStrut(2));
        barra.add(leyenda);
        barra.add(Box.createVerticalStrut(4));
        return barra;
    }

    private JLabel crearIndicador() {
        JLabel lbl = new JLabel();
        lbl.setFont(Estilo.fuente(Font.BOLD, 17));
        lbl.setForeground(Estilo.TEXTO);
        return lbl;
    }

    //tarjeta pequena con un punto de color y el texto del contador
    private JPanel crearTarjetaContador(JLabel etiqueta, Color acento) {
        JPanel punto = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(acento);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        punto.setOpaque(false);
        punto.setPreferredSize(new Dimension(14, 14));

        Estilo.Tarjeta tarjeta = new Estilo.Tarjeta(Color.WHITE, 14, 8);
        tarjeta.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JPanel centrado = new JPanel(new java.awt.GridBagLayout());
        centrado.setOpaque(false);
        centrado.add(punto);
        tarjeta.add(centrado);
        tarjeta.add(etiqueta);
        return tarjeta;
    }

    //cuadrito redondeado de color que se usa en la leyenda
    private JLabel crearCuadroLeyenda(Color fondo, Color borde) {
        JLabel cuadro = new JLabel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                g2.setColor(borde);
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                g2.dispose();
            }
        };
        cuadro.setPreferredSize(new Dimension(22, 22));
        return cuadro;
    }

    private JLabel crearTextoLeyenda(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(Estilo.fuente(Font.PLAIN, 13));
        lbl.setForeground(Estilo.TEXTO);
        return lbl;
    }

    //crea la tarjeta de una zona (por ejemplo "Zona A") con un recuadro por cada parqueo
    //la cuadricula de recuadros se guarda en panelesZona para poder cambiar sus columnas al redimensionar
    private JPanel crearPanelZona(String zona, List<Parqueo> parqueos) {
        JPanel cuadricula = new JPanel(new GridLayout(0, COLUMNAS_INICIALES, SEPARACION, SEPARACION));
        cuadricula.setOpaque(false);
        long libres = parqueos.stream().filter(Parqueo::isDisponible).count();
        for (Parqueo p : parqueos) {
            cuadricula.add(crearCelda(p));
        }
        panelesZona.add(cuadricula);

        JLabel titulo = new JLabel("Zona " + zona);
        titulo.setFont(Estilo.fuente(Font.BOLD, 18));
        titulo.setForeground(Estilo.PRIMARIO);
        Estilo.Insignia resumen = new Estilo.Insignia(libres + " de " + parqueos.size() + " disponibles",
                libres > 0 ? VERDE_FONDO : ROJO_FONDO, libres > 0 ? new Color(20, 110, 55) : ROJO_BORDE);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(titulo, BorderLayout.WEST);
        cabecera.add(resumen, BorderLayout.EAST);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        Estilo.Tarjeta tarjeta = new Estilo.Tarjeta(Color.WHITE, 16, 12);
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(cuadricula, BorderLayout.CENTER);
        return tarjeta;
    }

    //barra lateral con el boton para volver al inicio
    private JPanel crearPanelOpciones() {
        JButton btInicio = new JButton();
        btInicio.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                generarTicketGUI inicio = new generarTicketGUI();
                inicio.setLocationRelativeTo(null);
                inicio.setVisible(true);
                java.awt.Window ventana = javax.swing.SwingUtilities.getWindowAncestor(PanelParqueos.this);
                if (ventana != null) {
                    ventana.dispose();
                }
            }
        });
        return Estilo.barraLateral(btInicio);
    }

    //crea el recuadro de un parqueo: verde si esta disponible, rojo si esta ocupado
    private JPanel crearCelda(Parqueo parqueo) {
        boolean libre = parqueo.isDisponible();
        String estado = libre ? "Disponible" : "Ocupado";

        JLabel codigo = new JLabel(parqueo.getCodigo(), SwingConstants.CENTER);
        codigo.setFont(Estilo.fuente(Font.BOLD, 18));
        codigo.setForeground(Estilo.TEXTO);

        JLabel lblEstadoCelda = new JLabel(estado, SwingConstants.CENTER);
        lblEstadoCelda.setFont(Estilo.fuente(Font.BOLD, 11));
        lblEstadoCelda.setForeground(libre ? new Color(20, 110, 55) : ROJO_BORDE);

        Color borde = libre ? VERDE_BORDE : ROJO_BORDE;
        //la celda se dibuja redondeada, pero sigue siendo un JPanel con el color de fondo y el codigo como nombre
        JPanel celda = new JPanel(new GridLayout(2, 1)) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(borde);
                g2.setStroke(new java.awt.BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                g2.dispose();
            }
        };
        celda.setOpaque(false);
        celda.setName(parqueo.getCodigo());
        celda.setBackground(libre ? VERDE_FONDO : ROJO_FONDO);
        celda.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
        celda.setPreferredSize(new Dimension(ANCHO_CELDA, ALTO_CELDA));
        celda.setToolTipText(parqueo.getCodigo() + " - " + estado);
        celda.add(codigo);
        celda.add(lblEstadoCelda);
        return celda;
    }

    //calcula cuantas columnas caben segun el ancho disponible y se las pone a cada zona
    private void ajustarColumnas() {
        int anchoDisponible = scroll.getViewport().getWidth() - 100;
        int columnas = anchoDisponible <= 0
                ? COLUMNAS_INICIALES
                : Math.max(1, anchoDisponible / (ANCHO_CELDA + SEPARACION));

        for (JPanel zona : panelesZona) {
            GridLayout grid = (GridLayout) zona.getLayout();
            if (grid.getColumns() != columnas) {
                grid.setColumns(columnas);
                zona.revalidate();
            }
        }
    }

    /**
     * Panel que contiene las zonas una debajo de otra. Implementa Scrollable
     * para que siempre ocupe el ancho de la ventana y asi las columnas se
     * puedan adaptar sin que aparezca barra horizontal.
     */
    private static class ContenedorZonas extends JPanel implements Scrollable {

        ContenedorZonas() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Estilo.FONDO);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
