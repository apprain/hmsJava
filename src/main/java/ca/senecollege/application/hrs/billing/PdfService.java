package ca.senecollege.application.hrs.billing;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.FileOutputStream;

public class PdfService {

    public void generateInvoice(String filePath, InvoiceData data) throws Exception {

        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));

        document.open();

        // Title
        Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD);
        Paragraph title = new Paragraph("Final Hotel Invoice", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Guest Name: " + data.getGuestName()));
        document.add(new Paragraph("Reservation ID: " + data.getReservationId()));
        document.add(new Paragraph(" "));

        // Table
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);

        addRow(table, "Room Charges", data.getRoomCharges());
        addRow(table, "Add-ons", data.getAddonTotal());
        addRow(table, "Tax (13%)", data.getTax());
        addRow(table, "Total", data.getTotal());
        addRow(table, "Paid", data.getPaid());
        addRow(table, "Balance", data.getBalance());

        document.add(table);

        document.add(new Paragraph("\nThank you for staying with us!"));

        document.close();
    }

    private void addRow(PdfPTable table, String label, double amount) {
        PdfPCell c1 = new PdfPCell(new Phrase(label));
        PdfPCell c2 = new PdfPCell(new Phrase(String.format("$%.2f", amount)));
        table.addCell(c1);
        table.addCell(c2);
    }
}
