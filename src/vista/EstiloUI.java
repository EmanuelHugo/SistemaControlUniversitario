package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;

public class EstiloUI {
    public static final Color VERDE_UAEM = new Color(27, 94, 32);
    public static final Color VERDE_OSCURO = new Color(20, 70, 24);
    public static final Color DORADO_UAEM = new Color(180, 142, 48);
    public static final Color FONDO_CLARO = new Color(245, 247, 245);
    public static final Color ROJO_ERROR = new Color(183, 28, 28);
    public static final Color AZUL_ACCION = new Color(21, 101, 192);

    public static final Font FONT_TITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);

    public static JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(26);
        tabla.setFont(FONT_NORMAL);
        tabla.setSelectionBackground(new Color(200, 230, 201));
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setGridColor(new Color(220, 225, 220));
        JTableHeader header = tabla.getTableHeader();
        header.setBackground(VERDE_UAEM);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_BOLD);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
    }

    public static JLabel crearLogoLabel(String rutaLogo, int ancho, int alto) {
        File f = (rutaLogo != null && !rutaLogo.isBlank() && new File(rutaLogo).exists())
                ? new File(rutaLogo)
                : new File("resources/LogoUAEM.png");
        if (f.exists()) {
            ImageIcon raw = new ImageIcon(f.getAbsolutePath());
            Image scaled = raw.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(scaled));
        }
        JLabel fallback = new JLabel("UAEMex");
        fallback.setFont(FONT_TITULO);
        fallback.setForeground(Color.WHITE);
        return fallback;
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Sistema Control Universitario", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
