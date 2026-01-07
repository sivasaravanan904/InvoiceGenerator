package com.invoice.util;

import com.invoice.model.Invoice;
import com.invoice.model.Item;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.Locale;

public class PdfGenerator {

    public static ByteArrayInputStream generateInvoicePdf(Invoice invoice) {

        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // (INR)
            NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

            // Fonts 
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            //  Header 
            Paragraph title = new Paragraph("INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            // company & customer details 
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(10);
            infoTable.setSpacingAfter(20);
            infoTable.setWidths(new float[]{1, 1});

            infoTable.addCell(getCell("Company Details", headerFont));
            infoTable.addCell(getCell("Customer Details", headerFont));

            infoTable.addCell(getCell(
                    invoice.getCompanyName() + "\n" + invoice.getCompanyAddress(),
                    bodyFont));

            infoTable.addCell(getCell(
                    invoice.getCustomerName() + "\n" + invoice.getCustomerEmail(),
                    bodyFont));

            document.add(infoTable);

            //  Items table 
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3, 1, 1.5f, 1, 1.5f, 1.5f});
            table.setSpacingBefore(10);

            addTableHeader(table, headerFont);

            for (Item item : invoice.getItems()) {
                double itemTotal = item.getQuantity() * item.getRate();
                double taxAmount = itemTotal * item.getTax() / 100;

                table.addCell(new PdfPCell(new Phrase(item.getName(), bodyFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(item.getQuantity()), bodyFont)));
                table.addCell(new PdfPCell(new Phrase(currency.format(item.getRate()), bodyFont)));
                table.addCell(new PdfPCell(new Phrase(item.getTax() + " %", bodyFont)));
                table.addCell(new PdfPCell(new Phrase(currency.format(taxAmount), bodyFont)));
                table.addCell(new PdfPCell(new Phrase(currency.format(itemTotal + taxAmount), bodyFont)));
            }

            document.add(table);

            // totals 
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(40);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setSpacingBefore(20);

            totalTable.addCell(getTotalCell("Subtotal:", headerFont));
            totalTable.addCell(getTotalCell(currency.format(invoice.getSubTotal()), bodyFont));

            totalTable.addCell(getTotalCell("Tax:", headerFont));
            totalTable.addCell(getTotalCell(currency.format(invoice.getTotalTax()), bodyFont));

            totalTable.addCell(getTotalCell("Grand Total:", headerFont));
            totalTable.addCell(getTotalCell(currency.format(invoice.getGrandTotal()), bodyFont));

            document.add(totalTable);

            // footer 
            document.add(new Paragraph("\nThank you for your business!", bodyFont));

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    //  methods 

    private static void addTableHeader(PdfPTable table, Font font) {
        String[] headers = {"Item", "Qty", "Rate", "Tax", "Tax Amount", "Total"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, font));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }

    private static PdfPCell getCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(10);
        return cell;
    }

    private static PdfPCell getTotalCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setPadding(5);
        return cell;
    }
}
