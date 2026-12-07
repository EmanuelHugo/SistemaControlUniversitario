package reportes;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import java.awt.Desktop;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PdfBaseUtil {
    public static final BaseColor VERDE_UAEM = new BaseColor(27, 94, 32);
    public static final BaseColor DORADO_UAEM = new BaseColor(180, 142, 48);
    public static final BaseColor GRIS_CLARO = new BaseColor(245, 247, 245);
    public static final BaseColor BORDE_GRIS = new BaseColor(210, 215, 210);

    public static final Font FONT_TITULO = new Font(Font.FontFamily.HELVETICA, 15, Font.BOLD, VERDE_UAEM);
    public static final Font FONT_SUBTITULO = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, DORADO_UAEM);
    public static final Font FONT_LABEL = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.DARK_GRAY);
    public static final Font FONT_NORMAL = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.BLACK);
    public static final Font FONT_TH = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
    public static final Font FONT_TD = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.BLACK);
    public static final Font FONT_PIE = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY);

    public static File prepararArchivoSalida(String nombreArchivo) {
        File dir = new File("reportes_generados");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, nombreArchivo);
    }

    public static void agregarEncabezado(Document doc, String rutaLogo, String titulo, String subtitulo) throws Exception {
        PdfPTable header = new PdfPTable(new float[]{1.4f, 4.6f});
        header.setWidthPercentage(100);
        header.setSpacingAfter(12f);

        PdfPCell cellLogo = new PdfPCell();
        cellLogo.setBorder(Rectangle.NO_BORDER);
        cellLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        File logoFile = resolverLogo(rutaLogo);
        if (logoFile != null && logoFile.exists()) {
            Image img = Image.getInstance(logoFile.getAbsolutePath());
            img.scaleToFit(72, 72);
            cellLogo.addElement(img);
        }
        header.addCell(cellLogo);

        PdfPCell cellInfo = new PdfPCell();
        cellInfo.setBorder(Rectangle.NO_BORDER);
        cellInfo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Paragraph pUniv = new Paragraph("UNIVERSIDAD AUTONOMA DEL ESTADO DE MEXICO", FONT_SUBTITULO);
        Paragraph pTit = new Paragraph(titulo, FONT_TITULO);
        Paragraph pSub = new Paragraph(subtitulo, FONT_NORMAL);
        Paragraph pFecha = new Paragraph("Fecha de emision: " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), FONT_PIE);
        cellInfo.addElement(pUniv);
        cellInfo.addElement(pTit);
        cellInfo.addElement(pSub);
        cellInfo.addElement(pFecha);
        header.addCell(cellInfo);

        doc.add(header);

        PdfPTable linea = new PdfPTable(1);
        linea.setWidthPercentage(100);
        PdfPCell sep = new PdfPCell(new Phrase(" "));
        sep.setBackgroundColor(DORADO_UAEM);
        sep.setFixedHeight(3f);
        sep.setBorder(Rectangle.NO_BORDER);
        linea.addCell(sep);
        linea.setSpacingAfter(12f);
        doc.add(linea);
    }

    private static File resolverLogo(String rutaLogo) {
        if (rutaLogo != null && !rutaLogo.isBlank()) {
            File f = new File(rutaLogo);
            if (f.exists()) return f;
        }
        File fallback = new File("resources/LogoUAEM.png");
        return fallback.exists() ? fallback : null;
    }

    public static PdfPCell celdaEncabezado(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, FONT_TH));
        c.setBackgroundColor(VERDE_UAEM);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(6f);
        c.setBorderColor(VERDE_UAEM);
        return c;
    }

    public static PdfPCell celdaDato(String texto, int alineacion, boolean sombreada) {
        PdfPCell c = new PdfPCell(new Phrase(texto != null ? texto : "-", FONT_TD));
        c.setHorizontalAlignment(alineacion);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(5f);
        c.setBorderColor(BORDE_GRIS);
        if (sombreada) {
            c.setBackgroundColor(GRIS_CLARO);
        }
        return c;
    }

    public static Paragraph lineaDato(String etiqueta, String valor) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(etiqueta + ": ", FONT_LABEL));
        p.add(new Chunk(valor != null ? valor : "-", FONT_NORMAL));
        p.setSpacingAfter(3f);
        return p;
    }

    public static void agregarPie(Document doc) throws Exception {
        Paragraph pie = new Paragraph(
            "\nDocumento generado automaticamente por el Sistema de Control Universitario (Java + MySQL + iText).",
            FONT_PIE
        );
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);
    }

    public static void abrirPdfSiEsPosible(File archivo) {
        try {
            if (archivo != null && archivo.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivo);
            }
        } catch (Exception ignored) {
            // En entornos sin visor GUI no interrumpe el flujo
        }
    }
}
