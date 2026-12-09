package sistemaParqueos;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Estilo visual comun de todas las pantallas (colores, fuentes, iconos y componentes
 * dibujados a mano). Asi las tres pantallas se ven iguales y el codigo del diseno
 * no se repite en cada una.
 *
 * Las pantallas lo aplican desde codigo, fuera de los bloques generados por NetBeans,
 * por eso los archivos .form y el disenador siguen funcionando como antes.
 */
public final class Estilo {

    //paleta: el verde azulado (0,102,102) es el mismo color de marca que ya tenia el proyecto
    public static final Color PRIMARIO = new Color(0, 102, 102);
    public static final Color PRIMARIO_OSCURO = new Color(3, 61, 64);
    public static final Color PRIMARIO_CLARO = new Color(224, 242, 241);
    public static final Color ACENTO = new Color(255, 176, 32);
    public static final Color ACENTO_HOVER = new Color(240, 158, 8);
    public static final Color FONDO = new Color(238, 244, 244);
    public static final Color TEXTO = new Color(28, 45, 50);
    public static final Color TEXTO_SUAVE = new Color(104, 125, 130);
    public static final Color BORDE = new Color(206, 221, 222);
    public static final Color VERDE = new Color(30, 150, 80);
    public static final Color VERDE_FONDO = new Color(214, 246, 224);
    public static final Color ROJO = new Color(200, 50, 50);
    public static final Color ROJO_FONDO = new Color(255, 221, 221);

    private static final String FUENTE = "Segoe UI";

    private Estilo() {
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font(FUENTE, estilo, tamano);
    }

    private static void calidad(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    // ------------------------------------------------------------------ iconos

    /**
     * Carga un icono de /imagenes, lo escala a tamano x tamano y lo pinta del color pedido.
     * Los iconos del proyecto son negros, asi se pueden usar blancos sobre fondo oscuro.
     * Devuelve null si el archivo no existe (el boton queda solo con texto).
     */
    public static ImageIcon icono(String archivo, Color color, int tamano) {
        try {
            URL url = Estilo.class.getResource("/imagenes/" + archivo);
            if (url == null) {
                return null;
            }
            BufferedImage origen = ImageIO.read(url);
            BufferedImage destino = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = destino.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(origen, 0, 0, tamano, tamano, null);
            g.setComposite(AlphaComposite.SrcIn);
            g.setColor(color);
            g.fillRect(0, 0, tamano, tamano);
            g.dispose();
            return new ImageIcon(destino);
        } catch (Exception e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ botones

    /** Da a un boton existente un aspecto redondeado con efecto al pasar el mouse. */
    public static void boton(AbstractButton b, Color fondo, Color fondoHover, Color texto, int radio) {
        b.setUI(new BotonUI(fondo, fondoHover, radio));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(texto);
        b.setFont(fuente(Font.BOLD, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        b.setIconTextGap(12);
    }

    private static final class BotonUI extends BasicButtonUI {

        private final Color fondo;
        private final Color hover;
        private final int radio;

        BotonUI(Color fondo, Color hover, int radio) {
            this.fondo = fondo;
            this.hover = hover;
            this.radio = radio;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            Color color = b.getModel().isPressed() ? hover.darker() : (b.getModel().isRollover() ? hover : fondo);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), radio * 2, radio * 2);
            g2.dispose();
            super.paint(g, c);
        }

        @Override
        protected void paintFocus(Graphics g, AbstractButton b, java.awt.Rectangle viewRect,
                java.awt.Rectangle textRect, java.awt.Rectangle iconRect) {
            //sin rectangulo punteado de foco
        }
    }

    /**
     * Barra lateral comun de Parqueos e Historial: titulo "Opciones" y el boton Inicio.
     * Recibe el boton ya creado para que conserve los eventos que tenga cada pantalla.
     */
    public static JPanel barraLateral(javax.swing.JButton inicio) {
        Degradado panel = new Degradado(PRIMARIO, PRIMARIO_OSCURO);
        panel.setLayout(new javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(130, 600));
        panel.setBorder(BorderFactory.createEmptyBorder(26, 12, 20, 12));

        JLabel opciones = new JLabel("Opciones");
        opciones.setFont(fuente(Font.BOLD, 16));
        opciones.setForeground(Color.WHITE);
        opciones.setAlignmentX(Component.CENTER_ALIGNMENT);

        inicio.setText("Inicio");
        boton(inicio, new Color(255, 255, 255, 0), new Color(255, 255, 255, 40), Color.WHITE, 14);
        inicio.setIcon(icono("icons8-home-48.png", Color.WHITE, 34));
        inicio.setVerticalTextPosition(SwingConstants.BOTTOM);
        inicio.setHorizontalTextPosition(SwingConstants.CENTER);
        inicio.setIconTextGap(6);
        inicio.setAlignmentX(Component.CENTER_ALIGNMENT);
        inicio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        panel.add(opciones);
        panel.add(javax.swing.Box.createVerticalStrut(24));
        panel.add(inicio);
        panel.add(javax.swing.Box.createVerticalGlue());
        return panel;
    }

    // ------------------------------------------------------------------ campos de texto

    /** Campo de texto con borde redondeado que cambia de color al tener el foco. */
    public static void campo(JTextComponent c) {
        c.setFont(fuente(Font.PLAIN, 15));
        c.setForeground(TEXTO);
        c.setBackground(Color.WHITE);
        c.setCaretColor(PRIMARIO);
        BordeRedondo borde = new BordeRedondo(BORDE, 12, 9, 14);
        c.setBorder(borde);
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                borde.color = PRIMARIO;
                c.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                borde.color = BORDE;
                c.repaint();
            }
        });
    }

    private static final class BordeRedondo extends AbstractBorder {

        Color color;
        private final int radio;
        private final int vertical;
        private final int horizontal;

        BordeRedondo(Color color, int radio, int vertical, int horizontal) {
            this.color = color;
            this.radio = radio;
            this.vertical = vertical;
            this.horizontal = horizontal;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(color == PRIMARIO ? 2f : 1.2f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, radio * 2, radio * 2);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(vertical + 2, horizontal, vertical + 2, horizontal);
        }
    }

    // ------------------------------------------------------------------ paneles

    /** Panel con degradado vertical y dos circulos decorativos suaves. */
    public static class Degradado extends JPanel {

        private final Color arriba;
        private final Color abajo;

        public Degradado(Color arriba, Color abajo) {
            this.arriba = arriba;
            this.abajo = abajo;
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            g2.setPaint(new GradientPaint(0, 0, arriba, 0, getHeight(), abajo));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 14));
            g2.fillOval(-getWidth() / 3, getHeight() - getWidth() / 2, getWidth() * 4 / 5, getWidth() * 4 / 5);
            g2.setColor(new Color(255, 255, 255, 10));
            g2.fillOval(getWidth() / 2, getHeight() - getWidth() / 3, getWidth(), getWidth());
            g2.dispose();
        }
    }

    /** Tarjeta blanca de esquinas redondeadas con una sombra suave. */
    public static class Tarjeta extends JPanel {

        private static final int SOMBRA = 6;
        private final int radio;
        private final Color relleno;

        public Tarjeta(int relleno_interno) {
            this(Color.WHITE, 18, relleno_interno);
        }

        public Tarjeta(Color relleno, int radio, int relleno_interno) {
            this.relleno = relleno;
            this.radio = radio;
            setOpaque(false);
            int m = SOMBRA + relleno_interno;
            setBorder(BorderFactory.createEmptyBorder(m, m, m + 2, m));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            for (int i = SOMBRA; i >= 1; i--) {
                g2.setColor(new Color(0, 60, 60, 7));
                g2.fillRoundRect(SOMBRA - i, SOMBRA - i + 2, getWidth() - 2 * (SOMBRA - i),
                        getHeight() - 2 * (SOMBRA - i) - 2, radio * 2 + i, radio * 2 + i);
            }
            g2.setColor(relleno);
            g2.fillRoundRect(SOMBRA, SOMBRA, getWidth() - 2 * SOMBRA, getHeight() - 2 * SOMBRA - 2, radio * 2, radio * 2);
            g2.dispose();
        }
    }

    /** Etiqueta en forma de pastilla (usada para el estado y los contadores). */
    public static class Insignia extends JLabel {

        private Color relleno = VERDE_FONDO;

        public Insignia(String texto, Color relleno, Color letra) {
            super(texto, SwingConstants.CENTER);
            this.relleno = relleno;
            setForeground(letra);
            setFont(fuente(Font.BOLD, 12));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            g2.setColor(relleno);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ barras de desplazamiento

    /** Barra de desplazamiento delgada y redondeada. */
    public static void scroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        JScrollBar v = sp.getVerticalScrollBar();
        v.setUI(new BarraUI());
        v.setPreferredSize(new Dimension(10, 10));
        v.setUnitIncrement(18);
        v.setOpaque(false);
        JScrollBar h = sp.getHorizontalScrollBar();
        h.setUI(new BarraUI());
        h.setPreferredSize(new Dimension(10, 10));
        h.setOpaque(false);
    }

    private static final class BarraUI extends BasicScrollBarUI {

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0, 102, 102, 120);
            trackColor = new Color(0, 0, 0, 0);
        }

        private static javax.swing.JButton sinBoton() {
            javax.swing.JButton b = new javax.swing.JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected javax.swing.JButton createDecreaseButton(int orientation) {
            return sinBoton();
        }

        @Override
        protected javax.swing.JButton createIncreaseButton(int orientation) {
            return sinBoton();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            //pista transparente
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            calidad(g2);
            g2.setColor(isThumbRollover() || isDragging ? new Color(0, 102, 102, 190) : thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ tablas

    /**
     * Estilo de tabla moderno: encabezado de color, filas alternadas, sin cuadricula,
     * y el estado (columna estadoCol) como pastilla de color. Las columnas se indican
     * por posicion; si no existen se pasa -1.
     */
    public static void tabla(JTable t, int montoCol, int estadoCol) {
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setForeground(TEXTO);
        t.setFont(fuente(Font.PLAIN, 14));
        t.setSelectionBackground(PRIMARIO_CLARO);
        t.setSelectionForeground(TEXTO);
        t.setFocusable(false);

        DefaultTableCellRenderer normal = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabla, valor, sel, false, fila, col);
                if (col == montoCol && valor instanceof Number) {
                    l.setText(String.format("RD$ %,.2f", ((Number) valor).doubleValue()));
                    l.setHorizontalAlignment(SwingConstants.RIGHT);
                    l.setFont(fuente(Font.BOLD, 14));
                } else {
                    l.setHorizontalAlignment(SwingConstants.LEFT);
                    l.setFont(col == 0 ? fuente(Font.BOLD, 14) : fuente(Font.PLAIN, 14));
                }
                l.setForeground(col == 0 ? PRIMARIO : TEXTO);
                l.setBackground(sel ? PRIMARIO_CLARO : (fila % 2 == 0 ? Color.WHITE : new Color(247, 251, 251)));
                l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                return l;
            }
        };
        t.setDefaultRenderer(Object.class, normal);
        t.setDefaultRenderer(Number.class, normal);
        t.setDefaultRenderer(Double.class, normal);

        if (estadoCol >= 0 && estadoCol < t.getColumnCount()) {
            t.getColumnModel().getColumn(estadoCol).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                        boolean foco, int fila, int col) {
                    JPanel p = new JPanel(new GridBagLayout());
                    p.setOpaque(true);
                    p.setBackground(sel ? PRIMARIO_CLARO : (fila % 2 == 0 ? Color.WHITE : new Color(247, 251, 251)));
                    String texto = valor == null ? "" : valor.toString();
                    if (!texto.isEmpty()) {
                        boolean activo = texto.equalsIgnoreCase("Activo");
                        p.add(new Insignia(texto,
                                activo ? new Color(255, 236, 196) : VERDE_FONDO,
                                activo ? new Color(150, 90, 0) : VERDE));
                    }
                    return p;
                }
            });
        }

        JTableHeader cab = t.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setPreferredSize(new Dimension(100, 44));
        cab.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel,
                    boolean foco, int fila, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tabla, valor, false, false, fila, col);
                l.setBackground(PRIMARIO);
                l.setForeground(Color.WHITE);
                l.setFont(fuente(Font.BOLD, 13));
                l.setHorizontalAlignment(col == montoCol ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                l.setOpaque(true);
                return l;
            }
        });
    }

    /** Calcula el ancho que ocupa un texto con una fuente (ayuda para alinear). */
    public static int ancho(String texto, Font f) {
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        FontMetrics fm = g.getFontMetrics(f);
        int w = fm.stringWidth(texto);
        g.dispose();
        return w;
    }
}
