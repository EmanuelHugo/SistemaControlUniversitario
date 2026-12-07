package vista;

import conexion.ConfigDB;
import conexion.TransaccionXAManager.ResultadoXA;
import controlador.LoginController;
import daos.AlumnoDAO;
import daos.AsignacionDAO;
import daos.FinancieroDAO;
import daos.InscripcionDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import modelos.Alumno;
import modelos.Asignacion;
import modelos.Inscripcion;
import modelos.Pago;
import reportes.ComprobantePagoPDF;
import reportes.PdfBaseUtil;
import reportes.ReporteAlumnoPDF;
import seguridad.SesionUsuario;
import servicios.PagoDistribuidoService;
import servicios.PagoDistribuidoService.ResumenPreinscripcion;

public class VentanaAlumno extends JFrame {
    private final int idAlumno = SesionUsuario.getIdPersonaActiva();
    private final String periodo = ConfigDB.getPeriodoActual();

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final AsignacionDAO asignacionDAO = new AsignacionDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final FinancieroDAO financieroDAO = new FinancieroDAO();
    private final PagoDistribuidoService pagoService = new PagoDistribuidoService();
    private final LoginController loginController = new LoginController();

    private Alumno alumnoActual;
    private final JLabel lblInfoAlumno = new JLabel();
    private final JLabel lblSaldoHeader = new JLabel();
    private final JLabel lblResumenPago = new JLabel();
    private final JLabel lblEstadoSaldo = new JLabel();

    private final DefaultTableModel modDisponibles = new DefaultTableModel(
        new String[]{"ID Asig", "Materia", "Grupo", "Docente", "Cupo", "Costo ($)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modPreinscritas = new DefaultTableModel(
        new String[]{"ID Insc", "Materia", "Grupo", "Docente", "Costo ($)", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modCalificaciones = new DefaultTableModel(
        new String[]{"Materia", "Docente", "Grupo", "Semestre", "Parcial 1", "Parcial 2", "Final", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel modPagos = new DefaultTableModel(
        new String[]{"Folio", "Periodo", "Materias", "Monto ($)", "Metodo", "Fecha", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable tblDisponibles = new JTable(modDisponibles);
    private final JTable tblPreinscritas = new JTable(modPreinscritas);
    private final JTable tblCalificaciones = new JTable(modCalificaciones);
    private final JTable tblPagos = new JTable(modPagos);
    private final JTextArea txtLogXA = new JTextArea(6, 60);
    private final JComboBox<String> cmbMetodo = new JComboBox<>(new String[]{"SALDO_CUENTA", "TARJETA", "TRANSFERENCIA", "EFECTIVO"});
    private final JCheckBox chkSimularFallo = new JCheckBox("Simular fallo en Fase 2 (probar XA ROLLBACK)");
    private List<Pago> listaPagosCache;

    public VentanaAlumno() {
        setTitle("Portal del Alumno - Sistema de Control Universitario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 740);
        setLocationRelativeTo(null);

        EstiloUI.estilizarTabla(tblDisponibles);
        EstiloUI.estilizarTabla(tblPreinscritas);
        EstiloUI.estilizarTabla(tblCalificaciones);
        EstiloUI.estilizarTabla(tblPagos);

        JPanel root = new JPanel(new BorderLayout());
        root.add(crearHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstiloUI.FONT_BOLD);
        tabs.addTab("Preinscripcion y Pago (XA 2PC)", crearTabPreinscripcionYPago());
        tabs.addTab("Mis Materias, Docentes y Calificaciones", crearTabCalificaciones());
        tabs.addTab("Mis Comprobantes de Pago", crearTabPagos());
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
        lblInfoAlumno.setForeground(Color.WHITE);
        lblInfoAlumno.setFont(EstiloUI.FONT_SUBTITULO);
        izq.add(lblInfoAlumno);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        der.setOpaque(false);
        lblSaldoHeader.setForeground(new Color(255, 241, 118));
        lblSaldoHeader.setFont(EstiloUI.FONT_SUBTITULO);
        JButton btnBoleta = EstiloUI.crearBoton("Mi Reporte PDF", EstiloUI.DORADO_UAEM);
        btnBoleta.addActionListener(e -> descargarMiReporte());
        JButton btnSalir = EstiloUI.crearBoton("Cerrar Sesion", EstiloUI.ROJO_ERROR);
        btnSalir.addActionListener(e -> loginController.cerrarSesion(this));
        der.add(lblSaldoHeader);
        der.add(btnBoleta);
        der.add(btnSalir);

        header.add(izq, BorderLayout.WEST);
        header.add(der, BorderLayout.EAST);
        return header;
    }

    private JPanel crearTabPreinscripcionYPago() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior: materias disponibles vs materias preinscritas
        JPanel pnlDisp = new JPanel(new BorderLayout(4, 4));
        pnlDisp.setBorder(BorderFactory.createTitledBorder("1. Materias disponibles de tu carrera (" + periodo + ")"));
        pnlDisp.add(new JScrollPane(tblDisponibles), BorderLayout.CENTER);
        JButton btnPreinscribir = EstiloUI.crearBoton("Preinscribir Materia Seleccionada", EstiloUI.AZUL_ACCION);
        btnPreinscribir.addActionListener(e -> preinscribirSeleccionada());
        pnlDisp.add(btnPreinscribir, BorderLayout.SOUTH);

        JPanel pnlPre = new JPanel(new BorderLayout(4, 4));
        pnlPre.setBorder(BorderFactory.createTitledBorder("2. Materias preinscritas pendientes de pago"));
        pnlPre.add(new JScrollPane(tblPreinscritas), BorderLayout.CENTER);
        JButton btnQuitar = EstiloUI.crearBoton("Quitar Materia Preinscrita", EstiloUI.ROJO_ERROR);
        btnQuitar.addActionListener(e -> quitarPreinscrita());
        pnlPre.add(btnQuitar, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlDisp, pnlPre);
        split.setResizeWeight(0.5);
        panel.add(split, BorderLayout.CENTER);

        // Panel inferior: resumen de pago + boton XA + log 2PC
        JPanel pnlPago = new JPanel(new BorderLayout(8, 8));
        pnlPago.setBorder(BorderFactory.createTitledBorder("3. Pago de Inscripcion Semestral (Transaccion Distribuida XA entre bd_academica y bd_financiera)"));

        JPanel pnlResumen = new JPanel(new GridLayout(2, 1, 4, 4));
        lblResumenPago.setFont(EstiloUI.FONT_SUBTITULO);
        lblEstadoSaldo.setFont(EstiloUI.FONT_BOLD);
        pnlResumen.add(lblResumenPago);
        pnlResumen.add(lblEstadoSaldo);

        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pnlAcciones.add(new JLabel("Metodo de pago:"));
        pnlAcciones.add(cmbMetodo);
        pnlAcciones.add(chkSimularFallo);
        JButton btnPagar = EstiloUI.crearBoton("Pagar Inscripcion (Ejecutar XA 2PC)", EstiloUI.VERDE_UAEM);
        btnPagar.addActionListener(e -> ejecutarPagoDistribuido());
        pnlAcciones.add(btnPagar);

        JPanel pnlTopPago = new JPanel(new BorderLayout());
        pnlTopPago.add(pnlResumen, BorderLayout.NORTH);
        pnlTopPago.add(pnlAcciones, BorderLayout.SOUTH);
        pnlPago.add(pnlTopPago, BorderLayout.NORTH);

        txtLogXA.setEditable(false);
        txtLogXA.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLogXA.setBackground(new Color(24, 28, 24));
        txtLogXA.setForeground(new Color(165, 245, 165));
        pnlPago.add(new JScrollPane(txtLogXA), BorderLayout.CENTER);

        panel.add(pnlPago, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabCalificaciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(tblCalificaciones), BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefrescar = EstiloUI.crearBoton("Actualizar", EstiloUI.AZUL_ACCION);
        btnRefrescar.addActionListener(e -> cargarTodo());
        JButton btnPdf = EstiloUI.crearBoton("Descargar Mi Reporte de Calificaciones (PDF)", EstiloUI.VERDE_UAEM);
        btnPdf.addActionListener(e -> descargarMiReporte());
        sur.add(btnRefrescar);
        sur.add(btnPdf);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabPagos() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(tblPagos), BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnComp = EstiloUI.crearBoton("Descargar Comprobante Seleccionado (PDF)", EstiloUI.VERDE_UAEM);
        btnComp.addActionListener(e -> descargarComprobanteSeleccionado());
        sur.add(btnComp);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void cargarTodo() {
        try {
            alumnoActual = alumnoDAO.buscarPorId(idAlumno);
            if (alumnoActual == null) return;

            lblInfoAlumno.setText("<html>" + alumnoActual.getNombreCompleto() +
                " (" + alumnoActual.getMatricula() + ")<br><small>" +
                alumnoActual.getNombreCarrera() + " | " + alumnoActual.getNombreCentro() + "</small></html>");
            lblSaldoHeader.setText("Saldo disponible: $" + alumnoActual.getSaldoDisponible());

            // Disponibles
            modDisponibles.setRowCount(0);
            List<Asignacion> disp = asignacionDAO.listarDisponiblesParaAlumno(idAlumno, alumnoActual.getIdCarrera(), periodo);
            for (Asignacion a : disp) {
                modDisponibles.addRow(new Object[]{
                    a.getIdAsignacion(), a.getNombreMateria(), a.getClaveGrupo(),
                    a.getNombreDocente(), a.getInscritosActuales() + "/" + a.getCupoMaximo(), a.getCostoMateria()
                });
            }

            // Preinscritas + resumen saldo
            ResumenPreinscripcion res = pagoService.obtenerResumenPago(idAlumno, periodo);
            modPreinscritas.setRowCount(0);
            for (Inscripcion i : res.materiasPendientes) {
                modPreinscritas.addRow(new Object[]{
                    i.getIdInscripcion(), i.getNombreMateria(), i.getClaveGrupo(),
                    i.getNombreDocente(), i.getCostoMateria(), i.getEstado()
                });
            }

            lblResumenPago.setText("Materias preinscritas: " + res.cantidadMaterias +
                "   |   Total a pagar: $" + res.montoTotal +
                "   |   Tu saldo disponible: $" + res.saldoDisponible);
            if (res.cantidadMaterias == 0) {
                lblEstadoSaldo.setText("No tienes materias pendientes de pago en el periodo " + periodo + ".");
                lblEstadoSaldo.setForeground(Color.DARK_GRAY);
            } else if (res.saldoSuficiente) {
                lblEstadoSaldo.setText("SALDO SUFICIENTE: Puedes completar tu inscripcion con transaccion distribuida XA.");
                lblEstadoSaldo.setForeground(EstiloUI.VERDE_UAEM);
            } else {
                BigDecimal faltan = res.montoTotal.subtract(res.saldoDisponible);
                lblEstadoSaldo.setText("SALDO INSUFICIENTE: Te faltan $" + faltan + " (solicita recarga al Administrador).");
                lblEstadoSaldo.setForeground(EstiloUI.ROJO_ERROR);
            }

            // Calificaciones (todas sus materias activas)
            modCalificaciones.setRowCount(0);
            for (Inscripcion i : inscripcionDAO.listarPorAlumno(idAlumno)) {
                modCalificaciones.addRow(new Object[]{
                    i.getNombreMateria(), i.getNombreDocente(), i.getClaveGrupo(), i.getSemestre(),
                    i.getParcial1() != null ? i.getParcial1() : "-",
                    i.getParcial2() != null ? i.getParcial2() : "-",
                    i.getCalificacionFinal() != null ? i.getCalificacionFinal() : "Pendiente",
                    i.getEstado()
                });
            }

            // Pagos propios
            modPagos.setRowCount(0);
            listaPagosCache = financieroDAO.listarPagosPorAlumno(idAlumno);
            for (Pago p : listaPagosCache) {
                modPagos.addRow(new Object[]{
                    p.getFolioRecibo(), p.getPeriodo(), p.getCantidadMaterias(), p.getMontoTotal(),
                    p.getMetodoPago(), PagoDistribuidoService.formatearFecha(p.getFechaPago()), p.getEstado()
                });
            }
        } catch (Exception ex) {
            EstiloUI.error(this, "Error cargando informacion del alumno: " + ex.getMessage());
        }
    }

    private void preinscribirSeleccionada() {
        int fila = tblDisponibles.getSelectedRow();
        if (fila < 0) {
            EstiloUI.info(this, "Selecciona una materia disponible para preinscribir.");
            return;
        }
        int idAsig = (int) modDisponibles.getValueAt(fila, 0);
        try {
            inscripcionDAO.preinscribir(idAlumno, idAsig);
            cargarTodo();
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }

    private void quitarPreinscrita() {
        int fila = tblPreinscritas.getSelectedRow();
        if (fila < 0) {
            EstiloUI.info(this, "Selecciona una materia preinscrita para quitar.");
            return;
        }
        int idInsc = (int) modPreinscritas.getValueAt(fila, 0);
        try {
            inscripcionDAO.eliminarPreinscripcion(idInsc, idAlumno);
            cargarTodo();
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }

    private void ejecutarPagoDistribuido() {
        String metodo = (String) cmbMetodo.getSelectedItem();
        boolean simularFallo = chkSimularFallo.isSelected();

        try {
            List<Inscripcion> materiasAntes = inscripcionDAO.listarPreinscritasPorAlumnoYPeriodo(idAlumno, periodo);
            ResultadoXA<Pago> res = pagoService.pagarInscripcionSemestral(idAlumno, periodo, metodo, simularFallo);
            txtLogXA.setText(res.logFases);

            if (res.exito && res.datos != null) {
                File pdf = ComprobantePagoPDF.generar(res.datos, materiasAntes);
                PdfBaseUtil.abrirPdfSiEsPosible(pdf);
                cargarTodo();
                EstiloUI.info(this,
                    "Pago exitoso via Transaccion Distribuida XA (2PC).\n" +
                    "Folio: " + res.datos.getFolioRecibo() + "\n" +
                    "Comprobante generado en: " + pdf.getPath());
            } else {
                cargarTodo();
                EstiloUI.error(this, "Pago no completado (XA ROLLBACK aplicado):\n" + res.mensaje);
            }
        } catch (Exception ex) {
            EstiloUI.error(this, "Error procesando pago: " + ex.getMessage());
        }
    }

    private void descargarMiReporte() {
        try {
            File pdf = ReporteAlumnoPDF.generar(idAlumno);
            PdfBaseUtil.abrirPdfSiEsPosible(pdf);
            EstiloUI.info(this, "Reporte academico generado en:\n" + pdf.getAbsolutePath());
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }

    private void descargarComprobanteSeleccionado() {
        int fila = tblPagos.getSelectedRow();
        if (fila < 0 || listaPagosCache == null || fila >= listaPagosCache.size()) {
            EstiloUI.info(this, "Selecciona un pago de la tabla.");
            return;
        }
        try {
            Pago p = listaPagosCache.get(fila);
            List<Inscripcion> mats = inscripcionDAO.listarPorAlumno(idAlumno);
            File pdf = ComprobantePagoPDF.generar(p, mats);
            PdfBaseUtil.abrirPdfSiEsPosible(pdf);
            EstiloUI.info(this, "Comprobante generado en:\n" + pdf.getAbsolutePath());
        } catch (Exception ex) {
            EstiloUI.error(this, ex.getMessage());
        }
    }
}
