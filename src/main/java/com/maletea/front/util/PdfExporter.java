package com.maletea.front.util;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Div;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.maletea.App;
import com.maletea.model.Item;
import com.maletea.model.Trip;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Crea un PDF con la lista de equipaje, para imprimirla o llevarla en el móvil. */
public final class PdfExporter {

    private static final DeviceRgb INK = new DeviceRgb(44, 53, 40);
    private static final DeviceRgb INK_SOFT = new DeviceRgb(95, 106, 89);
    private static final DeviceRgb GREEN = new DeviceRgb(70, 87, 63);
    private static final DeviceRgb LINE = new DeviceRgb(220, 220, 210);
    private static final float MARGIN = 38;
    private static final float BOX = 11;

    private final PdfFont text = font("InstrumentSans-Regular");
    private final PdfFont medium = font("InstrumentSans-Medium");
    private final PdfFont serif = font("InstrumentSerif-Italic");

    // iText no permite usar una misma fuente en dos documentos: hace falta un exportador nuevo cada vez.
    private PdfExporter() throws IOException {
    }

    public static void export(Trip trip, Path file) throws IOException {
        // Primero en memoria: si algo falla, no se estropea un PDF que ya existiera.
        byte[] pdf = new PdfExporter().create(trip);
        Files.write(file, pdf);
    }

    /** Nombre propuesto para el archivo, sin los caracteres que Windows no admite. */
    public static String fileName(Trip trip) {
        return "Maletea - " + trip.getDestination().replaceAll("[\\\\/:*?\"<>|]", "") + ".pdf";
    }

    private byte[] create(Trip trip) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PdfDocument pdf = new PdfDocument(new PdfWriter(bytes));
        pdf.getDocumentInfo().setTitle("Lista de equipaje: " + trip.getDestination());
        try (Document document = new Document(pdf, PageSize.A4)) {
            document.setMargins(MARGIN, MARGIN, MARGIN, MARGIN);
            document.setFont(text).setFontSize(10).setFontColor(INK);
            document.add(new Paragraph("maletea").setFont(medium).setFontSize(14).setFontColor(GREEN));
            document.add(new Paragraph(trip.getDestination()).setFont(serif).setFontSize(38)
                    .setMultipliedLeading(1).setMarginTop(8).setMarginBottom(2));
            document.add(new Paragraph(trip.getSummary() + ". " + trip.getProgressText() + ".")
                    .setFontColor(INK_SOFT).setMarginBottom(4));
            for (String category : trip.getCategories()) {
                document.add(createCategory(pdf, category, trip.getItemsOf(category)));
            }
        }
        return bytes.toByteArray();
    }

    private Div createCategory(PdfDocument pdf, String category, List<Item> items) {
        Table table = new Table(UnitValue.createPercentArray(new float[]{5, 80, 15})).useAllAvailableWidth();
        // El título es la cabecera de la tabla: si la categoría ocupa dos páginas, se repite.
        table.addHeaderCell(new Cell(1, 3).add(new Paragraph(category).setFont(medium).setFontSize(12))
                .setBorder(Border.NO_BORDER).setBorderBottom(new SolidBorder(GREEN, 1)).setPadding(0).setPaddingBottom(4));
        for (Item item : items) {
            table.addCell(row(new Cell().add(createBox(pdf, item.isPacked()))));
            table.addCell(row(new Cell().add(new Paragraph(item.getName()))));
            table.addCell(row(new Cell().add(new Paragraph("× " + item.getQuantity())
                    .setTextAlignment(TextAlignment.RIGHT))));
        }
        return new Div().add(table).setMarginTop(10).setKeepTogether(items.size() <= 15);
    }

    private static Cell row(Cell cell) {
        return cell.setBorder(Border.NO_BORDER).setBorderBottom(new SolidBorder(LINE, 0.5f))
                .setPadding(2).setPaddingLeft(0).setPaddingRight(0).setVerticalAlignment(VerticalAlignment.MIDDLE);
    }

    /** Casilla vacía para marcar a mano, o verde con su marca si ya está guardado. */
    private static Image createBox(PdfDocument pdf, boolean packed) {
        PdfFormXObject drawing = new PdfFormXObject(new Rectangle(BOX, BOX));
        PdfCanvas canvas = new PdfCanvas(drawing, pdf);
        canvas.setLineWidth(0.8f).setStrokeColor(packed ? GREEN : INK_SOFT).setFillColor(GREEN)
                .rectangle(0.5, 0.5, BOX - 1, BOX - 1);
        if (packed) {
            canvas.fillStroke();
            canvas.setLineWidth(1.3f).setStrokeColor(ColorConstants.WHITE)
                    .moveTo(2.6, 5.6).lineTo(4.6, 3.4).lineTo(8.4, 7.8).stroke();
        } else {
            canvas.stroke();
        }
        return new Image(drawing);
    }

    private static PdfFont font(String name) throws IOException {
        try (InputStream file = App.class.getResourceAsStream("front/fonts/" + name + ".ttf")) {
            return PdfFontFactory.createFont(file.readAllBytes(), "Identity-H",
                    PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
        }
    }
}
