package reportes;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import modelos.Inscripcion;
import modelos.Pago;
import servicios.PagoDistribuidoService;

public class ComprobantePagoPDF {

    public static File generar(Pago pago, List<Inscripcion> materiasPagadas) throws Exception {
        if (pago == null) {
            throw new IllegalArgumentException("Pago invalido.");
        }

        File archivo = PdfBaseUtil.prepararArchivoSalida("Comprobante_Pago_" + pago.getFolioRecibo() + ".pdf");
        Document doc = new Document(PageSize.LETTER, 40, 40, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(archivo));
        doc.open();

        PdfBaseUtil.agregarEncabezado(
            doc,
            pago.getRutaLogoCentro(),
            "COMPROBANTE OFICIAL DE PAGO DE INSCRIPCION",
            pago.getNombreCentro() != null ? pago.getNombreCentro() : "Control Escolar Universitario"
        );

        doc.add(PdfBaseUtil.lineaDato("Folio de recibo", pago.getFolioRecibo()));
        doc.add(PdfBaseUtil.lineaDato("Alumno", pago.getNombreAlumno()));
        doc.add(PdfBaseUtil.lineaDato("Matricula", pago.getMatriculaAlumno()));
        doc.add(PdfBaseUtil.lineaDato("Periodo escolar", pago.getPeriodo()));
        doc.add(PdfBaseUtil.lineaDato("Metodo de pago", pago.getMetodoPago()));
        doc.add(PdfBaseUtil.lineaDato("Fecha y hora de transaccion", PagoDistribuidoService.formatearFecha(pago.getFechaPago())));
        doc.add(PdfBaseUtil.lineaDato("Cantidad de materias pagadas", String.valueOf(pago.getCantidadMaterias())));
        doc.add(PdfBaseUtil.lineaDato("Monto total abonado", "$" + pago.getMontoTotal() + " MXN"));
        doc.add(new Paragraph(" "));

        if (materiasPagadas != null && !materiasPagadas.isEmpty()) {
            PdfPTable tabla = new PdfPTable(new float[]{2.8f, 1.2f, 2.2f, 1.1f});
            tabla.setWidthPercentage(100);
            tabla.addCell(PdfBaseUtil.celdaEncabezado("Materia"));
            tabla.addCell(PdfBaseUtil.celdaEncabezado("Grupo"));
            tabla.addCell(PdfBaseUtil.celdaEncabezado("Docente"));
            tabla.addCell(PdfBaseUtil.celdaEncabezado("Costo"));

            boolean alt = false;
            for (Inscripcion i : materiasPagadas) {
                tabla.addCell(PdfBaseUtil.celdaDato(i.getNombreMateria(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getClaveGrupo(), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(i.getNombreDocente(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato("$" + i.getCostoMateria(), Element.ALIGN_RIGHT, alt));
                alt = !alt;
            }
            doc.add(tabla);
        }

        doc.add(new Paragraph("\nTransaccion confirmada mediante protocolo distribuido XA (Two-Phase Commit) entre bd_academica y bd_financiera.", PdfBaseUtil.FONT_PIE));
        PdfBaseUtil.agregarPie(doc);
        doc.close();
        return archivo;
    }
}
