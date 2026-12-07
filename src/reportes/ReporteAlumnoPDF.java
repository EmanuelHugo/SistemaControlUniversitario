package reportes;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import daos.AlumnoDAO;
import daos.InscripcionDAO;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import modelos.Alumno;
import modelos.Inscripcion;
import seguridad.SesionUsuario;

public class ReporteAlumnoPDF {

    public static File generar(int idAlumno) throws Exception {
        if (SesionUsuario.esDocente()) {
            throw new SecurityException("Los docentes no pueden generar boletas individuales de alumnos.");
        }
        if (SesionUsuario.esAlumno() && SesionUsuario.getIdPersonaActiva() != idAlumno) {
            throw new SecurityException("Solo puedes descargar tu propio reporte academico.");
        }

        Alumno alumno = new AlumnoDAO().buscarPorId(idAlumno);
        if (alumno == null) {
            throw new IllegalArgumentException("Alumno no encontrado.");
        }
        List<Inscripcion> inscripciones = new InscripcionDAO().listarPorAlumno(idAlumno);

        File archivo = PdfBaseUtil.prepararArchivoSalida("Reporte_Alumno_" + alumno.getMatricula() + ".pdf");
        Document doc = new Document(PageSize.LETTER, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(archivo));
        doc.open();

        PdfBaseUtil.agregarEncabezado(
            doc,
            alumno.getRutaLogoCentro(),
            "REPORTE ACADEMICO Y CALIFICACIONES DEL ALUMNO",
            alumno.getNombreCentro()
        );

        doc.add(PdfBaseUtil.lineaDato("Nombre completo", alumno.getNombreCompleto()));
        doc.add(PdfBaseUtil.lineaDato("Matricula", alumno.getMatricula()));
        doc.add(PdfBaseUtil.lineaDato("Carrera", alumno.getNombreCarrera()));
        doc.add(PdfBaseUtil.lineaDato("Semestre actual", String.valueOf(alumno.getSemestre())));
        doc.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(new float[]{2.2f, 2.0f, 0.9f, 0.7f, 0.7f, 0.7f, 0.8f, 1.0f});
        tabla.setWidthPercentage(100);
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Materia"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Docente"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Grupo"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Sem."));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("P1"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("P2"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Final"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Estado"));

        BigDecimal suma = BigDecimal.ZERO;
        int contCalif = 0;

        if (inscripciones.isEmpty()) {
            doc.add(new Paragraph("El alumno no tiene materias registradas.", PdfBaseUtil.FONT_NORMAL));
        } else {
            boolean alt = false;
            for (Inscripcion i : inscripciones) {
                tabla.addCell(PdfBaseUtil.celdaDato(i.getNombreMateria(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getNombreDocente(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getClaveGrupo(), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(String.valueOf(i.getSemestre()), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getParcial1() != null ? i.getParcial1().toString() : "-", Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getParcial2() != null ? i.getParcial2().toString() : "-", Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getCalificacionFinal() != null ? i.getCalificacionFinal().toString() : "Pend.", Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getEstado(), Element.ALIGN_CENTER, alt));
                if (i.getCalificacionFinal() != null) {
                    suma = suma.add(i.getCalificacionFinal());
                    contCalif++;
                }
                alt = !alt;
            }
            doc.add(tabla);
        }

        doc.add(new Paragraph(" "));
        if (contCalif > 0) {
            BigDecimal prom = suma.divide(BigDecimal.valueOf(contCalif), 2, RoundingMode.HALF_UP);
            doc.add(PdfBaseUtil.lineaDato("Promedio general (materias evaluadas)", prom.toString()));
        } else {
            doc.add(PdfBaseUtil.lineaDato("Promedio general", "Sin calificaciones finales aun"));
        }

        PdfBaseUtil.agregarPie(doc);
        doc.close();
        return archivo;
    }
}
