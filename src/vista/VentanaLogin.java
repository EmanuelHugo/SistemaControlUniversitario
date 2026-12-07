package vista;

import controlador.LoginController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class VentanaLogin extends JFrame {
    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final LoginController controller = new LoginController();

    public VentanaLogin() {
        setTitle("Sistema de Control Universitario - Inicio de Sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 460);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstiloUI.FONDO_CLARO);

        // Encabezado institucional
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(EstiloUI.VERDE_UAEM);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        header.add(EstiloUI.crearLogoLabel("resources/LogoUAEM.png", 64, 64), BorderLayout.WEST);

        JPanel titulos = new JPanel(new GridBagLayout());
        titulos.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.anchor = GridBagConstraints.WEST;
        JLabel lblUniv = new JLabel("CONTROL UNIVERSITARIO");
        lblUniv.setFont(EstiloUI.FONT_TITULO);
        lblUniv.setForeground(Color.WHITE);
        titulos.add(lblUniv, g);

        g.gridy = 1;
        JLabel lblSub = new JLabel("Acceso seguro por rol (MySQL localhost)");
        lblSub.setFont(EstiloUI.FONT_NORMAL);
        lblSub.setForeground(new Color(230, 245, 230));
        titulos.add(lblSub, g);
        header.add(titulos, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Formulario central
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(EstiloUI.FONDO_CLARO);
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 8, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        JLabel lblU = new JLabel("Usuario:");
        lblU.setFont(EstiloUI.FONT_BOLD);
        form.add(lblU, c);

        c.gridx = 1;
        txtUsuario.setFont(EstiloUI.FONT_NORMAL);
        txtUsuario.setPreferredSize(new Dimension(220, 32));
        form.add(txtUsuario, c);

        c.gridx = 0; c.gridy = 1;
        JLabel lblP = new JLabel("Contrasena:");
        lblP.setFont(EstiloUI.FONT_BOLD);
        form.add(lblP, c);

        c.gridx = 1;
        txtPassword.setFont(EstiloUI.FONT_NORMAL);
        txtPassword.setPreferredSize(new Dimension(220, 32));
        form.add(txtPassword, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        c.insets = new Insets(18, 6, 8, 6);
        JButton btnLogin = EstiloUI.crearBoton("Iniciar Sesion", EstiloUI.VERDE_UAEM);
        btnLogin.setPreferredSize(new Dimension(200, 38));
        btnLogin.addActionListener(e -> intentarLogin());
        form.add(btnLogin, c);

        getRootPane().setDefaultButton(btnLogin);
        root.add(form, BorderLayout.CENTER);

        // Guia rapida de usuarios de prueba
        JLabel lblDemo = new JLabel(
            "<html><center><b>Usuarios de prueba:</b><br>" +
            "Admin: admin / admin123 &nbsp;|&nbsp; Docente: docente1 / docente123<br>" +
            "Alumnos: alumno1, alumno2 (saldo OK), alumno3 (saldo insuf.) / alumno123</center></html>",
            SwingConstants.CENTER
        );
        lblDemo.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        lblDemo.setForeground(Color.DARK_GRAY);
        lblDemo.setBorder(BorderFactory.createEmptyBorder(8, 12, 14, 12));
        root.add(lblDemo, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void intentarLogin() {
        controller.iniciarSesion(this, txtUsuario.getText(), new String(txtPassword.getPassword()));
    }
}
