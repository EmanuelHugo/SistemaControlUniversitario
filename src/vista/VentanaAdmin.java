package vista;

import conexion.ConfigDB;
import controlador.LoginController;
import daos.AlumnoDAO;
import daos.AsignacionDAO;
import daos.CarreraDAO;
import daos.CentroUniversitarioDAO;
import daos.DocenteDAO;
import daos.FinancieroDAO;
import daos.GrupoDAO;
import daos.InscripcionDAO;
import daos.MateriaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelos.Alumno;
import modelos.Asignacion;
import modelos.Carrera;
import modelos.CentroUniversitario;
import modelos.CuentaCentro;
import modelos.Docente;
import modelos.Grupo;
import modelos.Materia;
import modelos.Pago;
import reportes.PdfBaseUtil;
import reportes.ReporteAlumnoPDF;
import reportes.ReporteCapitalCUPDF;
import reportes.ReporteDocentePDF;
import seguridad.SesionUsuario;
import servicios.PagoDistribuidoService;

public class VentanaAdmin extends JFrame {
    private final String periodo = ConfigDB.getPeriodoActual();
    private final LoginController loginController = new LoginController();

    private final CentroUniversitarioDAO centroDAO = new CentroUniversitarioDAO();
    private final CarreraDAO carreraDAO = new CarreraDAO();
    private final MateriaDAO materiaDAO = new MateriaDAO();
    private final GrupoDAO grupoDAO = new GrupoDAO();
    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final DocenteDAO docenteDAO = new DocenteDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final FinancieroDAO financieroDAO = new FinancieroDAO();

    // Tab 1: Inscritos vs No Inscritos
    private final JComboBox<String> cmbFiltroInsc = new JComboBox<>(new String[]{"TODOS", "INSCRITO", "NO INSCRITO"});
    private final JLabel lblConteoInsc = new JLabel();
    private final DefaultTableModel modEstadoInsc = new DefaultTableModel(
        new String[]{"ID", "Matricula", "Alumno", "Carrera", "Centro Univ.", "Sem.", "Pagadas", "Pendientes", "Adeudo ($)", "Estatus"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblEstadoInsc = new JTable(modEstadoInsc);

    // Tab 2: Capital por CU
    private final DefaultTableModel modCapitalCU = new DefaultTableModel(
        new String[]{"ID CU", "Clave", "Centro Universitario", "Pagos Registrados", "Capital Total ($)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblCapitalCU = new JTable(modCapitalCU);
    private final DefaultTableModel modPagosGlobal = new DefaultTableModel(
        new String[]{"Folio", "Matricula", "Alumno", "Centro Univ.", "Periodo", "Materias", "Monto ($)", "Metodo", "Fecha"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblPagosGlobal = new JTable(modPagosGlobal);

    // Tab 3: Alumnos
    private final DefaultTableModel modAlumnos = new DefaultTableModel(
        new String[]{"ID", "Matricula", "Nombre", "Edad", "Carrera", "Centro Univ.", "Sem.", "Saldo Disp. ($)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblAlumnos = new JTable(modAlumnos);

    // Tab 4: Docentes
    private final DefaultTableModel modDocentes = new DefaultTableModel(
        new String[]{"ID", "No. Empleado", "Nombre", "Especialidad", "Centro Univ.", "Correo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblDocentes = new JTable(modDocentes);

    // Tab 5: Catalogos
    private final DefaultTableModel modCentros = new DefaultTableModel(
        new String[]{"ID", "Clave", "Nombre Centro", "Direccion", "Ruta Logo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblCentros = new JTable(modCentros);

    private final DefaultTableModel modCarreras = new DefaultTableModel(
        new String[]{"ID", "Clave", "Carrera", "Centro Universitario"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblCarreras = new JTable(modCarreras);

    private final DefaultTableModel modMaterias = new DefaultTableModel(
        new String[]{"ID", "Materia", "Carrera", "Creditos", "Sem.", "Costo ($)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblMaterias = new JTable(modMaterias);

    private final DefaultTableModel modGrupos = new DefaultTableModel(
        new String[]{"ID", "Clave Grupo", "Carrera", "Semestre", "Aula", "Cupo Max."}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblGrupos = new JTable(modGrupos);

    private final DefaultTableModel modAsignaciones = new DefaultTableModel(
        new String[]{"ID", "Periodo", "Materia", "Grupo", "Docente", "Carrera", "Inscritos/Cupo"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblAsignaciones = new JTable(modAsignaciones);

    // Tab 6: Auditoria
    private final DefaultTableModel modAudAcad = new DefaultTableModel(
        new String[]{"ID", "Tabla", "Accion", "Reg. ID", "Usuario BD", "Usuario App", "Fecha", "Detalles"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblAudAcad = new JTable(modAudAcad);

    private final DefaultTableModel modAudFin = new DefaultTableModel(
        new String[]{"ID", "Tipo", "Ref. ID", "Monto ($)", "Saldo Ant.", "Saldo Nvo.", "Usuario App", "Fecha", "Detalles"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblAudFin = new JTable(modAudFin);

    public VentanaAdmin() {
        setTitle("Panel de Administrador - Sistema de Control Universitario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setLocationRelativeTo(null);

        for (JTable t : new JTable[]{tblEstadoInsc, tblCapitalCU, tblPagosGlobal, tblAlumnos, tblDocentes,
                tblCentros, tblCarreras, tblMaterias, tblGrupos, tblAsignaciones, tblAudAcad, tblAudFin}) {
            EstiloUI.estilizarTabla(t);
        }

        JPanel root = new JPanel(new BorderLayout());
        root.add(crearHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstiloUI.FONT_BOLD);
        tabs.addTab("Inscritos vs No Inscritos", crearTabEstadoInscripcion());
        tabs.addTab("Capital por Centro Universitario", crearTabCapitalCU());
        tabs.addTab("Alumnos y Saldo", crearTabAlumnos());
        tabs.addTab("Docentes", crearTabDocentes());
        tabs.addTab("Catalogos y Asignaciones", crearTabCatalogos());
        tabs.addTab("Auditoria (2 BD)", crearTabAuditoria());
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        recargarTodo();
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(EstiloUI.VERDE_UAEM);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izq.setOpaque(false);
        izq.add(EstiloUI.crearLogoLabel("resources/LogoUAEM.png", 48, 48));
        JLabel lbl = new JLabel("<html>PANEL ADMINISTRADOR — " + SesionUsuario.getUsuarioActual().getNombreCompleto() +
            "<br><small>Gestion total de catalogos, reportes y cuentas (los pagos de inscripcion son exclusivos del rol ALUMNO)</small></html>");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(EstiloUI.FONT_SUBTITULO);
        izq.add(lbl);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        der.setOpaque(false);
        JButton btnRefrescar = EstiloUI.crearBoton("Actualizar Todo", EstiloUI.AZUL_ACCION);
        btnRefrescar.addActionListener(e -> recargarTodo());
        JButton btnSalir = EstiloUI.crearBoton("Cerrar Sesion", EstiloUI.ROJO_ERROR);
        btnSalir.addActionListener(e -> loginController.cerrarSesion(this));
        der.add(btnRefrescar);
        der.add(btnSalir);

        header.add(izq, BorderLayout.WEST);
        header.add(der, BorderLayout.EAST);
        return header;
    }

    private JPanel crearTabEstadoInscripcion() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        top.add(new JLabel("Periodo: " + periodo + "   |   Filtrar por estatus:"));
        cmbFiltroInsc.addActionListener(e -> cargarEstadoInscripcion());
        top.add(cmbFiltroInsc);
        lblConteoInsc.setFont(EstiloUI.FONT_BOLD);
        lblConteoInsc.setForeground(EstiloUI.VERDE_UAEM);
        top.add(lblConteoInsc);
        p.add(top, BorderLayout.NORTH);

        p.add(new JScrollPane(tblEstadoInsc), BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTabCapitalCU() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlCU = new JPanel(new BorderLayout(6, 6));
        pnlCU.setBorder(BorderFactory.createTitledBorder("Cuenta General (Capital) por Centro Universitario - bd_financiera"));
        pnlCU.add(new JScrollPane(tblCapitalCU), BorderLayout.CENTER);
        JPanel acc = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnPdfCU = EstiloUI.crearBoton("Descargar Reporte Capital del CU (PDF)", EstiloUI.DORADO_UAEM);
        btnPdfCU.addActionListener(e -> {
            int f = tblCapitalCU.getSelectedRow();
            if (f < 0) { EstiloUI.info(this, "Selecciona un Centro Universitario."); return; }
            int idCU = (int) modCapitalCU.getValueAt(f, 0);
            try {
                File pdf = ReporteCapitalCUPDF.generar(idCU);
                PdfBaseUtil.abrirPdfSiEsPosible(pdf);
                EstiloUI.info(this, "Reporte de Capital generado en:\n" + pdf.getAbsolutePath());
            } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
        });
        acc.add(btnPdfCU);
        pnlCU.add(acc, BorderLayout.SOUTH);

        JPanel pnlPagos = new JPanel(new BorderLayout(6, 6));
        pnlPagos.setBorder(BorderFactory.createTitledBorder("Historial de Pagos de Inscripcion (solo consulta; el pago lo realiza el alumno)"));
        pnlPagos.add(new JScrollPane(tblPagosGlobal), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlCU, pnlPagos);
        split.setResizeWeight(0.42);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearTabAlumnos() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tblAlumnos), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton btnNuevo = EstiloUI.crearBoton("Registrar Alumno", EstiloUI.VERDE_UAEM);
        btnNuevo.addActionListener(e -> dialogoNuevoAlumno());

        JButton btnRecarga = EstiloUI.crearBoton("Recargar Saldo a Alumno (SP)", EstiloUI.AZUL_ACCION);
        btnRecarga.addActionListener(e -> recargarSaldoSeleccionado());

        JButton btnPdf = EstiloUI.crearBoton("Descargar Reporte Alumno (PDF)", EstiloUI.DORADO_UAEM);
        btnPdf.addActionListener(e -> {
            int f = tblAlumnos.getSelectedRow();
            if (f < 0) { EstiloUI.info(this, "Selecciona un alumno."); return; }
            int idAlu = (int) modAlumnos.getValueAt(f, 0);
            try {
                File pdf = ReporteAlumnoPDF.generar(idAlu);
                PdfBaseUtil.abrirPdfSiEsPosible(pdf);
                EstiloUI.info(this, "Reporte generado en:\n" + pdf.getAbsolutePath());
            } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
        });

        botones.add(btnNuevo);
        botones.add(btnRecarga);
        botones.add(btnPdf);
        p.add(botones, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTabDocentes() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(tblDocentes), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton btnNuevo = EstiloUI.crearBoton("Registrar Docente", EstiloUI.VERDE_UAEM);
        btnNuevo.addActionListener(e -> dialogoNuevoDocente());

        JButton btnPdf = EstiloUI.crearBoton("Descargar Reporte Docente (PDF)", EstiloUI.DORADO_UAEM);
        btnPdf.addActionListener(e -> {
            int f = tblDocentes.getSelectedRow();
            if (f < 0) { EstiloUI.info(this, "Selecciona un docente."); return; }
            int idDoc = (int) modDocentes.getValueAt(f, 0);
            try {
                File pdf = ReporteDocentePDF.generar(idDoc);
                PdfBaseUtil.abrirPdfSiEsPosible(pdf);
                EstiloUI.info(this, "Reporte docente generado en:\n" + pdf.getAbsolutePath());
            } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
        });

        botones.add(btnNuevo);
        botones.add(btnPdf);
        p.add(botones, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTabCatalogos() {
        JTabbedPane sub = new JTabbedPane();
        sub.addTab("Centros Universitarios", crearPanelConBoton(tblCentros, "Nuevo Centro Universitario", this::dialogoNuevoCentro));
        sub.addTab("Carreras", crearPanelConBoton(tblCarreras, "Nueva Carrera", this::dialogoNuevaCarrera));
        sub.addTab("Materias ($200-$300)", crearPanelConBoton(tblMaterias, "Nueva Materia", this::dialogoNuevaMateria));
        sub.addTab("Grupos", crearPanelConBoton(tblGrupos, "Nuevo Grupo", this::dialogoNuevoGrupo));
        sub.addTab("Asignaciones", crearPanelConBoton(tblAsignaciones, "Nueva Asignacion", this::dialogoNuevaAsignacion));

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(sub, BorderLayout.CENTER);
        return p;
    }

    private JPanel crearPanelConBoton(JTable tabla, String textoBtn, Runnable accion) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton b = EstiloUI.crearBoton(textoBtn, EstiloUI.VERDE_UAEM);
        b.addActionListener(e -> accion.run());
        sur.add(b);
        p.add(sur, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTabAuditoria() {
        JPanel pAcad = new JPanel(new BorderLayout());
        pAcad.setBorder(BorderFactory.createTitledBorder("Auditoria bd_academica (Triggers automaticos)"));
        pAcad.add(new JScrollPane(tblAudAcad), BorderLayout.CENTER);

        JPanel pFin = new JPanel(new BorderLayout());
        pFin.setBorder(BorderFactory.createTitledBorder("Movimientos y Auditoria bd_financiera (XA + SP + Triggers)"));
        pFin.add(new JScrollPane(tblAudFin), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pAcad, pFin);
        split.setResizeWeight(0.5);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        wrap.add(split, BorderLayout.CENTER);
        return wrap;
    }

    private void recargarTodo() {
        cargarEstadoInscripcion();
        cargarCapitalYPagos();
        cargarAlumnos();
        cargarDocentes();
        cargarCatalogos();
        cargarAuditoria();
    }

    private void cargarEstadoInscripcion() {
        try {
            modEstadoInsc.setRowCount(0);
            String filtro = (String) cmbFiltroInsc.getSelectedItem();
            List<Object[]> filas = inscripcionDAO.listarEstadoInscripcionAlumnos(periodo);
            int totalInsc = 0, totalNoInsc = 0;
            for (Object[] f : filas) {
                String est = (String) f[9];
                if ("INSCRITO".equals(est)) totalInsc++; else totalNoInsc++;
                if ("TODOS".equals(filtro) || est.equals(filtro)) {
                    modEstadoInsc.addRow(f);
                }
            }
            lblConteoInsc.setText("   Inscritos (Pagados): " + totalInsc + "   |   No Inscritos (Sin pago): " + totalNoInsc);
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void cargarCapitalYPagos() {
        try {
            modCapitalCU.setRowCount(0);
            for (CuentaCentro cc : financieroDAO.listarCuentasCentro()) {
                modCapitalCU.addRow(new Object[]{
                    cc.getIdCentro(), cc.getClaveCentro(), cc.getNombreCentro(), cc.getTotalPagos(), cc.getSaldoTotal()
                });
            }
            modPagosGlobal.setRowCount(0);
            for (Pago pg : financieroDAO.listarTodosLosPagos()) {
                modPagosGlobal.addRow(new Object[]{
                    pg.getFolioRecibo(), pg.getMatriculaAlumno(), pg.getNombreAlumno(), pg.getNombreCentro(),
                    pg.getPeriodo(), pg.getCantidadMaterias(), pg.getMontoTotal(), pg.getMetodoPago(),
                    PagoDistribuidoService.formatearFecha(pg.getFechaPago())
                });
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void cargarAlumnos() {
        try {
            modAlumnos.setRowCount(0);
            for (Alumno a : alumnoDAO.listarTodos()) {
                modAlumnos.addRow(new Object[]{
                    a.getIdAlumno(), a.getMatricula(), a.getNombreCompleto(), a.getEdad(),
                    a.getNombreCarrera(), a.getNombreCentro(), a.getSemestre(), a.getSaldoDisponible()
                });
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void cargarDocentes() {
        try {
            modDocentes.setRowCount(0);
            for (Docente d : docenteDAO.listarTodos()) {
                modDocentes.addRow(new Object[]{
                    d.getIdDocente(), d.getNumeroEmpleado(), d.getNombreCompleto(),
                    d.getEspecialidad(), d.getNombreCentro(), d.getCorreo()
                });
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void cargarCatalogos() {
        try {
            modCentros.setRowCount(0);
            for (CentroUniversitario c : centroDAO.listarTodos()) {
                modCentros.addRow(new Object[]{c.getIdCentro(), c.getClaveCentro(), c.getNombreCentro(), c.getDireccion(), c.getRutaLogo()});
            }
            modCarreras.setRowCount(0);
            for (Carrera c : carreraDAO.listarTodas()) {
                modCarreras.addRow(new Object[]{c.getIdCarrera(), c.getClaveCarrera(), c.getNombreCarrera(), c.getNombreCentro()});
            }
            modMaterias.setRowCount(0);
            for (Materia m : materiaDAO.listarTodas()) {
                modMaterias.addRow(new Object[]{m.getIdMateria(), m.getNombreMateria(), m.getNombreCarrera(), m.getCreditos(), m.getSemestreSugerido(), m.getCosto()});
            }
            modGrupos.setRowCount(0);
            for (Grupo g : grupoDAO.listarTodos()) {
                modGrupos.addRow(new Object[]{g.getIdGrupo(), g.getClaveGrupo(), g.getNombreCarrera(), g.getSemestre(), g.getAula(), g.getCupoMaximo()});
            }
            modAsignaciones.setRowCount(0);
            for (Asignacion a : asignacionDAO.listarTodas()) {
                modAsignaciones.addRow(new Object[]{a.getIdAsignacion(), a.getPeriodo(), a.getNombreMateria(), a.getClaveGrupo(), a.getNombreDocente(), a.getNombreCarrera(), a.getInscritosActuales() + "/" + a.getCupoMaximo()});
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void cargarAuditoria() {
        try {
            modAudAcad.setRowCount(0);
            for (Object[] r : inscripcionDAO.listarAuditoriaAcademica()) modAudAcad.addRow(r);
            modAudFin.setRowCount(0);
            for (Object[] r : financieroDAO.listarMovimientosFinancieros()) modAudFin.addRow(r);
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void recargarSaldoSeleccionado() {
        int f = tblAlumnos.getSelectedRow();
        if (f < 0) { EstiloUI.info(this, "Selecciona un alumno para recargar saldo."); return; }
        int idAlu = (int) modAlumnos.getValueAt(f, 0);
        String nom = (String) modAlumnos.getValueAt(f, 2);
        String entrada = JOptionPane.showInputDialog(this, "Monto a depositar a la cuenta de " + nom + " ($):", "500.00");
        if (entrada == null || entrada.isBlank()) return;
        try {
            BigDecimal monto = new BigDecimal(entrada.trim());
            financieroDAO.recargarSaldoAlumno(idAlu, monto);
            recargarTodo();
            EstiloUI.info(this, "Recarga exitosa de $" + monto + " aplicada en bd_financiera.");
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevoAlumno() {
        try {
            List<Carrera> carreras = carreraDAO.listarTodas();
            JComboBox<Carrera> cmbCarr = new JComboBox<>(carreras.toArray(new Carrera[0]));
            JTextField txtNom = new JTextField(), txtApP = new JTextField(), txtApM = new JTextField();
            JTextField txtCurp = new JTextField(), txtCorreo = new JTextField(), txtTel = new JTextField();
            JTextField txtFnac = new JTextField("2004-01-15"), txtMat = new JTextField(), txtSem = new JTextField("1");
            JTextField txtUser = new JTextField(), txtPass = new JTextField("alumno123"), txtSaldo = new JTextField("1000.00");

            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Nombre:")); form.add(txtNom);
            form.add(new JLabel("Apellido paterno:")); form.add(txtApP);
            form.add(new JLabel("Apellido materno:")); form.add(txtApM);
            form.add(new JLabel("CURP (18 chars):")); form.add(txtCurp);
            form.add(new JLabel("Correo:")); form.add(txtCorreo);
            form.add(new JLabel("Telefono:")); form.add(txtTel);
            form.add(new JLabel("Fecha nac. (YYYY-MM-DD):")); form.add(txtFnac);
            form.add(new JLabel("Matricula:")); form.add(txtMat);
            form.add(new JLabel("Carrera:")); form.add(cmbCarr);
            form.add(new JLabel("Semestre:")); form.add(txtSem);
            form.add(new JLabel("Usuario login:")); form.add(txtUser);
            form.add(new JLabel("Contrasena:")); form.add(txtPass);
            form.add(new JLabel("Saldo inicial ($):")); form.add(txtSaldo);

            if (JOptionPane.showConfirmDialog(this, form, "Registrar Alumno", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Alumno a = new Alumno();
                a.setNombre(txtNom.getText().trim());
                a.setApellidoPaterno(txtApP.getText().trim());
                a.setApellidoMaterno(txtApM.getText().trim());
                a.setCurp(txtCurp.getText().trim().toUpperCase());
                a.setCorreo(txtCorreo.getText().trim());
                a.setTelefono(txtTel.getText().trim());
                a.setFechaNacimiento(LocalDate.parse(txtFnac.getText().trim()));
                a.setMatricula(txtMat.getText().trim());
                a.setIdCarrera(((Carrera) cmbCarr.getSelectedItem()).getIdCarrera());
                a.setSemestre(Integer.parseInt(txtSem.getText().trim()));
                alumnoDAO.registrarAlumnoCompleto(a, txtUser.getText().trim(), txtPass.getText(), new BigDecimal(txtSaldo.getText().trim()));
                recargarTodo();
                EstiloUI.info(this, "Alumno y cuenta financiera registrados correctamente.");
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevoDocente() {
        try {
            List<CentroUniversitario> centros = centroDAO.listarTodos();
            JComboBox<CentroUniversitario> cmbCU = new JComboBox<>(centros.toArray(new CentroUniversitario[0]));
            JTextField txtNom = new JTextField(), txtApP = new JTextField(), txtApM = new JTextField();
            JTextField txtCurp = new JTextField(), txtCorreo = new JTextField(), txtTel = new JTextField();
            JTextField txtFnac = new JTextField("1982-06-10"), txtEmp = new JTextField(), txtEsp = new JTextField();
            JTextField txtUser = new JTextField(), txtPass = new JTextField("docente123");

            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Nombre:")); form.add(txtNom);
            form.add(new JLabel("Apellido paterno:")); form.add(txtApP);
            form.add(new JLabel("Apellido materno:")); form.add(txtApM);
            form.add(new JLabel("CURP (18 chars):")); form.add(txtCurp);
            form.add(new JLabel("Correo:")); form.add(txtCorreo);
            form.add(new JLabel("Telefono:")); form.add(txtTel);
            form.add(new JLabel("Fecha nac. (YYYY-MM-DD):")); form.add(txtFnac);
            form.add(new JLabel("Centro Universitario:")); form.add(cmbCU);
            form.add(new JLabel("Numero empleado:")); form.add(txtEmp);
            form.add(new JLabel("Especialidad:")); form.add(txtEsp);
            form.add(new JLabel("Usuario login:")); form.add(txtUser);
            form.add(new JLabel("Contrasena:")); form.add(txtPass);

            if (JOptionPane.showConfirmDialog(this, form, "Registrar Docente", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Docente d = new Docente();
                d.setNombre(txtNom.getText().trim());
                d.setApellidoPaterno(txtApP.getText().trim());
                d.setApellidoMaterno(txtApM.getText().trim());
                d.setCurp(txtCurp.getText().trim().toUpperCase());
                d.setCorreo(txtCorreo.getText().trim());
                d.setTelefono(txtTel.getText().trim());
                d.setFechaNacimiento(LocalDate.parse(txtFnac.getText().trim()));
                d.setIdCentro(((CentroUniversitario) cmbCU.getSelectedItem()).getIdCentro());
                d.setNumeroEmpleado(txtEmp.getText().trim());
                d.setEspecialidad(txtEsp.getText().trim());
                docenteDAO.registrarDocenteCompleto(d, txtUser.getText().trim(), txtPass.getText());
                recargarTodo();
                EstiloUI.info(this, "Docente registrado correctamente.");
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevoCentro() {
        JTextField txtNom = new JTextField(), txtClave = new JTextField(), txtDir = new JTextField(), txtLogo = new JTextField("resources/LogoUAEM.png");
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
        form.add(new JLabel("Nombre Centro:")); form.add(txtNom);
        form.add(new JLabel("Clave:")); form.add(txtClave);
        form.add(new JLabel("Direccion:")); form.add(txtDir);
        form.add(new JLabel("Ruta Logo:")); form.add(txtLogo);
        if (JOptionPane.showConfirmDialog(this, form, "Nuevo Centro Universitario", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                CentroUniversitario c = new CentroUniversitario(0, txtNom.getText().trim(), txtClave.getText().trim(), txtLogo.getText().trim(), txtDir.getText().trim(), "ACTIVO");
                centroDAO.insertar(c);
                recargarTodo();
            } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
        }
    }

    private void dialogoNuevaCarrera() {
        try {
            JComboBox<CentroUniversitario> cmb = new JComboBox<>(centroDAO.listarTodos().toArray(new CentroUniversitario[0]));
            JTextField txtNom = new JTextField(), txtClave = new JTextField();
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Centro Universitario:")); form.add(cmb);
            form.add(new JLabel("Nombre Carrera:")); form.add(txtNom);
            form.add(new JLabel("Clave:")); form.add(txtClave);
            if (JOptionPane.showConfirmDialog(this, form, "Nueva Carrera", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Carrera c = new Carrera();
                c.setIdCentro(((CentroUniversitario) cmb.getSelectedItem()).getIdCentro());
                c.setNombreCarrera(txtNom.getText().trim());
                c.setClaveCarrera(txtClave.getText().trim());
                carreraDAO.insertar(c);
                recargarTodo();
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevaMateria() {
        try {
            JComboBox<Carrera> cmb = new JComboBox<>(carreraDAO.listarTodas().toArray(new Carrera[0]));
            JTextField txtNom = new JTextField(), txtCred = new JTextField("8"), txtSem = new JTextField("1"), txtCosto = new JTextField("250.00");
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Carrera:")); form.add(cmb);
            form.add(new JLabel("Nombre Materia:")); form.add(txtNom);
            form.add(new JLabel("Creditos:")); form.add(txtCred);
            form.add(new JLabel("Semestre sugerido:")); form.add(txtSem);
            form.add(new JLabel("Costo fijo ($200 - $300):")); form.add(txtCosto);
            if (JOptionPane.showConfirmDialog(this, form, "Nueva Materia", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Materia m = new Materia();
                m.setIdCarrera(((Carrera) cmb.getSelectedItem()).getIdCarrera());
                m.setNombreMateria(txtNom.getText().trim());
                m.setCreditos(Integer.parseInt(txtCred.getText().trim()));
                m.setSemestreSugerido(Integer.parseInt(txtSem.getText().trim()));
                m.setCosto(new BigDecimal(txtCosto.getText().trim()));
                materiaDAO.insertar(m);
                recargarTodo();
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevoGrupo() {
        try {
            JComboBox<Carrera> cmb = new JComboBox<>(carreraDAO.listarTodas().toArray(new Carrera[0]));
            JTextField txtClave = new JTextField(), txtSem = new JTextField("1"), txtAula = new JTextField("Edificio A - 101"), txtCupo = new JTextField("30");
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Carrera:")); form.add(cmb);
            form.add(new JLabel("Clave Grupo:")); form.add(txtClave);
            form.add(new JLabel("Semestre:")); form.add(txtSem);
            form.add(new JLabel("Aula:")); form.add(txtAula);
            form.add(new JLabel("Cupo maximo:")); form.add(txtCupo);
            if (JOptionPane.showConfirmDialog(this, form, "Nuevo Grupo", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                Grupo g = new Grupo();
                g.setIdCarrera(((Carrera) cmb.getSelectedItem()).getIdCarrera());
                g.setClaveGrupo(txtClave.getText().trim());
                g.setSemestre(Integer.parseInt(txtSem.getText().trim()));
                g.setAula(txtAula.getText().trim());
                g.setCupoMaximo(Integer.parseInt(txtCupo.getText().trim()));
                grupoDAO.insertar(g);
                recargarTodo();
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }

    private void dialogoNuevaAsignacion() {
        try {
            JComboBox<Docente> cmbDoc = new JComboBox<>(docenteDAO.listarTodos().toArray(new Docente[0]));
            JComboBox<Materia> cmbMat = new JComboBox<>(materiaDAO.listarTodas().toArray(new Materia[0]));
            JComboBox<Grupo> cmbGrp = new JComboBox<>(grupoDAO.listarTodos().toArray(new Grupo[0]));
            JTextField txtPer = new JTextField(periodo);
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 4));
            form.add(new JLabel("Docente:")); form.add(cmbDoc);
            form.add(new JLabel("Materia:")); form.add(cmbMat);
            form.add(new JLabel("Grupo:")); form.add(cmbGrp);
            form.add(new JLabel("Periodo:")); form.add(txtPer);
            if (JOptionPane.showConfirmDialog(this, form, "Nueva Asignacion", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                asignacionDAO.insertar(
                    ((Docente) cmbDoc.getSelectedItem()).getIdDocente(),
                    ((Materia) cmbMat.getSelectedItem()).getIdMateria(),
                    ((Grupo) cmbGrp.getSelectedItem()).getIdGrupo(),
                    txtPer.getText().trim()
                );
                recargarTodo();
            }
        } catch (Exception ex) { EstiloUI.error(this, ex.getMessage()); }
    }
}
