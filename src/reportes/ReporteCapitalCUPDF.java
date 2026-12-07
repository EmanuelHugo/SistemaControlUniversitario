package reportes;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import daos.FinancieroDAO;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import modelos.CuentaCentro;
import modelos.Pago;
import seguridad.SesionUsuario;
import servicios.PagoDistribuidoService;

public class ReporteCapitalCUPDF {

    public static File generar(int idCentro) throws Exception {
        if (!SesionUsuario.esAdmin()) {
            throw new SecurityException("Solo el ADMINISTRADOR puede generar el reporte de capital del Centro Universitario.");
        }

        FinancieroDAO finDAO = new FinancieroDAO();
        CuentaCentro cuenta = finDAO.buscarCuentaCentro(idCentro);
        if (cuenta == null) {
            throw new IllegalArgumentException("No se encontro la cuenta del Centro Universitario.");
        }

        List<Pago> todosPagos = finDAO.listarTodosLosPagos();

        String clave = cuenta.getClaveCentro() != null ? cuenta.getClaveCentro() : ("CU_" + idCentro);
        File archivo = PdfBaseUtil.prepararArchivoSalida("Reporte_Capital_" + clave + ".pdf");
        Document doc = new Document(PageSize.LETTER, 40, 40, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(archivo));
        doc.open();

        PdfBaseUtil.agregarEncabezado(
            doc,
            cuenta.getRutaLogo(),
            "REPORTE DE CAPITAL GENERAL DEL CENTRO UNIVERSITARIO",
            cuenta.getNombreCentro()
        );

        doc.add(PdfBaseUtil.lineaDato("Centro Universitario", cuenta.getNombreCentro()));
        doc.add(PdfBaseUtil.lineaDato("Clave del plantel", clave));
        doc.add(PdfBaseUtil.lineaDato("Total de pagos registrados", String.valueOf(cuenta.getTotalPagos())));
        doc.add(PdfBaseUtil.lineaDato("MONTO TOTAL ACUMULADO (CAPITAL DEL CU)", "$" + cuenta.getSaldoTotal() + " MXN"));
        doc.add(new Paragraph(" "));

        PdfPTable tabla = new PdfPTable(new float[]{1.4f, 1.1f, 2.2f, 0.9f, 1.1f, 1.4f});
        tabla.setWidthPercentage(100);
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Folio"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Matricula"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Alumno"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Materias"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Monto"));
        tabla.addCell(PdfBaseUtil.celdaEncabezado("Fecha"));

        boolean alt = false;
        int encontrados = 0;
        for (Pago p : todosPagos) {
            if (p.getIdCentro() == idCentro && "PAGADO".equals(p.getEstado())) {
                tabla.addCell(PdfBaseUtil.celdaDato(p.getFolioRecibo(), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(p.getMatriculaAlumno(), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(p.getNombreAlumno(), Element.ALIGN_LEFT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(String.valueOf(p.getCantidadMaterias()), Element.ALIGN_CENTER, alt));
                tabla.addCell(PdfBaseUtil.celdaDato("$" + p.getMontoTotal(), Element.ALIGN_RIGHT, alt));
                tabla.addCell(PdfBaseUtil.celdaDato(PagoDistribuidoService.formatearFecha(p.getFechaPago()), Element.ALIGN_CENTER, alt));
                alt = !alt;
                encontrados++;
            }
        }

        if (encontrados > 0) {
            doc.add(tabla);
        } else {
            doc.add(new Paragraph("Aun no existen pagos registrados para este Centro Universitario.", PdfBaseUtil.FONT_NORMAL));
        }

        PdfBaseUtil.agregarPie(doc);
        doc.close();
        return archivo;
    }
}
