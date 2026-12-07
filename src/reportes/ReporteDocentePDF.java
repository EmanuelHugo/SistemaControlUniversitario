package reportes;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import daos.AsignacionDAO;
import daos.DocenteDAO;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import modelos.Asignacion;
import modelos.Docente;
import seguridad.SesionUsuario;

public class ReporteDocentePDF {

    public static File generar(int idDocente) throws Exception {
        if (SesionUsuario.esAlumno()) {
            throw new SecurityException("Los alumnos no tienen permiso para generar reportes de docentes.");
        }
        if (SesionUsuario.esDocente() && SesionUsuario.getIdPersonaActiva() != idDocente) {
            throw new SecurityException("Solo puedes descargar tu propio reporte de docente.");
        }

        Docente docente = new DocenteDAO().buscarPorId(idDocente);
        if (docente == null) {
            throw new IllegalArgumentException("Docente no encontrado.");
        }
        List<Asignacion> asignaciones = new AsignacionDAO().listarPorDocente(idDocente);

        File archivo = PdfBaseUtil.prepararArchivoSalida("Reporte_Docente_" + docente.getNumeroEmpleado() + ".pdf");
        Document doc = new Document(PageSize.LETTER, 40, 40, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(archivo));
        doc.open();

        PdfBaseUtil.agregarEncabezado(
            doc,
            docente.getRutaLogoCentro(),
            "REPORTE DE CARGA ACADEMICA DOCENTE",
            docente.getNombreCentro()
        );

        doc.add(PdfBaseUtil.lineaDato("Nombre completo", docente.getNombreCompleto()));
        doc.add(PdfBaseUtil.lineaDato("Numero de empleado", docente.getNumeroEmpleado()));
        doc.add(PdfBaseUtil.lineaDato("Especialidad", docente.getEspecialidad()));
        doc.add(PdfBaseUtil.lineaDato("Centro Universitario", docente.getNombreCentro()));
        doc.add(PdfBaseUtil.lineaDato("Correo institucional", docente.getCorreo()));
        doc.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(new float[]{2.5f, 1.1f, 0.9f, 2.3f, 1.0f});
        tabla.setWidthPercentage(100);
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Materia"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Grupo"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Semestre"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Carrera"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Periodo"));

        if (asignaciones.isEmpty()) {
            doc.add(new Paragraph("Sin asignaciones registradas actualmente.", PdfBaseUtil.FONT_NORMAL));
        } else {
            boolean alt = false;
            for (Asignacion a : asignaciones) {
                tabla.addCell(PdfBaseUtil.celdaDato(a.getNombreMateria(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(a.getClaveGrupo(), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(String.valueOf(a.getSemestre()), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(a.getNombreCarrera(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(a.getPeriodo(), Element.ALIGN_CENTER, alt));
                alt = !alt;
            }
            doc.add(tabla);
        }

        PdfBaseUtil.agregarPie(doc);
        doc.close();
        return archivo;
    }
}
