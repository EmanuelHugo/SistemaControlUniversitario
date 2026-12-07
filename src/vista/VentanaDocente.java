package vista;

import controlador.LoginController;
import daos.AsignacionDAO;
import daos.DocenteDAO;
import daos.InscripcionDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelos.Asignacion;
import modelos.Docente;
import modelos.Inscripcion;
import reportes.PdfBaseUtil;
import reportes.ReporteDocentePDF;
import seguridad.SesionUsuario;

public class VentanaDocente extends JFrame {
    private final int idDocente = SesionUsuario.getIdPersonaActiva();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final LoginController loginController = new LoginController();

    private final JLabel lblInfoDocente = new JLabel();
    private final DefaultTableModel modGrupos = new DefaultTableModel(
        new String[]{"ID Asig", "Materia", "Grupo", "Semestre", "Carrera", "Periodo", "Inscritos"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modAlumnos = new DefaultTableModel(
        new String[]{"ID Insc", "Matricula", "Alumno", "Materia", "Grupo", "Parcial 1", "Parcial 2", "Final"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblGrupos = new JTable(modGrupos);
    private final JTable tblAlumnos = new JTable(modAlumnos);
    private final JTextField txtP1 = new JTextField(6);
    private final JTextField txtP2 = new JTextField(6);

    public VentanaDocente() {
        setTitle("Portal del Docente - Sistema de Control Universitario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1060, 680);
        setLocationRelativeTo(null);

        EstiloUI.estilizarTabla(tblGrupos);
        EstiloUI.estilizarTabla(tblAlumnos);

        JPanel root = new JPanel(new BorderLayout());
        root.add(crearHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstiloUI.FONT_BOLD);
        tabs.addTab("Mis Materias y Grupos", crearTabGrupos());
        tabs.addTab("Captura de Calificaciones (Alumnos Inscritos)", crearTabCalificaciones());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        cargarTodo();
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(EstiloUI.VERDE_UAEM);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izq.setOpaque(false);
        izq.add(EstiloUI.crearLogoLabel("resources/LogoUAEM.png", 48, 48));
        lblInfoDocente.setForeground(Color.WHITE);
        lblInfoDocente.setFont(EstiloUI.FONT_SUBTITULO);
        izq.add(lblInfoDocente);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        der.setOpaque(false);
        JButton btnPdf = EstiloUI.crearBoton("Mi Reporte Docente (PDF)", EstiloUI.DORADO_UAEM);
        btnPdf.addActionListener(e -> descargarReporteDocente());
        JButton btnSalir = EstiloUI.crearBoton("Cerrar Sesion", EstiloUI.ROJO_ERROR);
        btnSalir.addActionListener(e -> loginController.cerrarSesion(this));
        der.add(btnPdf);
        der.add(btnSalir);

        header.add(izq, BorderLayout.WEST);
        header.add(der, BorderLayout.EAST);
        return header;
    }

    private JPanel crearTabGrupos() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tblGrupos), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTabCalificaciones() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tblAlumnos), BorderLayout.CENTER);

        tblAlumnos.getSelectionModel().addListSelectionListener(e -> {
            int f = tblAlumnos.getSelectedRow();
            if (f >= 0) {
                Object p1 = modAlumnos.getValueAt(f, 5);
                Object p2 = modAlumnos.getValueAt(f, 6);
                txtP1.setText(p1 != null && !"-".equals(p1.toString()) ? p1.toString() : "");
                txtP2.setText(p2 != null && !"-".equals(p2.toString()) ? p2.toString() : "");
            }
        });

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Actualizar calificaciones (escala 0.00 a 10.00)"));
        form.add(new JLabel("Parcial 1:"));
        form.add(txtP1);
        form.add(new JLabel("Parcial 2:"));
        form.add(txtP2);
        JButton btnGuardar = EstiloUI.crearBoton("Guardar Calificaciones", EstiloUI.VERDE_UAEM);
        btnGuardar.addActionListener(e -> guardarCalificaciones());
        JButton btnRefrescar = EstiloUI.crearBoton("Actualizar Lista", EstiloUI.AZUL_ACCION);
        btnRefrescar.addActionListener(e -> cargarTodo());
        form.add(btnGuardar);
        form.add(btnRefrescar);
        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private void cargarTodo() {
        try {
            Docente d = docenteDAO.buscarPorId(idDocente);
            if (d != null) {
                lblInfoDocente.setText("<html>Prof. " + d.getNombreCompleto() + " (" + d.getNumeroEmpleado() +
                    ")<br><small>" + d.getEspecialidad() + " | " + d.getNombreCentro() + "</small></html>");
            }

            modGrupos.setRowCount(0);
            for (Asignacion a : asignacionDAO.listarPorDocente(idDocente)) {
                modGrupos.addRow(new Object[]{
                    a.getIdAsignacion(), a.getNombreMateria(), a.getClaveGrupo(),
                    a.getSemestre(), a.getNombreCarrera(), a.getPeriodo(),
                    a.getInscritosActuales() + "/" + a.getCupoMaximo()
                });
            }

            modAlumnos.setRowCount(0);
            for (Inscripcion i : inscripcionDAO.listarInscritosPorDocente(idDocente)) {
                modAlumnos.addRow(new Object[]{
                    i.getIdInscripcion(), i.getMatricula(), i.getNombreAlumno(),
                    i.getNombreMateria(), i.getClaveGrupo(),
                    i.getParcial1() != null ? i.getParcial1() : "-",
                    i.getParcial2() != null ? i.getParcial2() : "-",
                    i.getCalificacionFinal() != null ? i.getCalificacionFinal() : "Pendiente"
                });
            }
        } catch (Exception ex) {
            EstiloUI.error(this, "Error cargando datos del docente: " + ex.getMessage());
        }
    }

    private void guardarCalificaciones() {
        int fila = tblAlumnos.getSelectedRow();
        if (fila < 0) {
            EstiloUI.info(this, "Selecciona un alumno de la tabla.");
            return;
        }
        int idInsc = (int) modAlumnos.getValueAt(fila, 0);
        try {
            BigDecimal p1 = txtP1.getText().isBlank() ? null : new BigDecimal(txtP1.getText().trim());
            BigDecimal p2 = txtP2.getText().isBlank() ? null : new BigDecimal(txtP2.getText().trim());
            inscripcionDAO.actualizarCalificaciones(idInsc, p1, p2, idDocente);
            cargarTodo();
            EstiloUI.info(this, "Calificaciones actualizadas (la calificacion final se calculo automaticamente).");
        } catch (NumberFormatException nfe) {
            EstiloUI.error(this, "Ingresa valores numericos validos entre 0.00 y 10.00.");
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }

    private void descargarReporteDocente() {
        try {
            File pdf = ReporteDocentePDF.generar(idDocente);
            PdfBaseUtil.abrirPdfSiEsPosible(pdf);
            EstiloUI.info(this, "Reporte docente generado en:\n" + pdf.getAbsolutePath());
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }
}
