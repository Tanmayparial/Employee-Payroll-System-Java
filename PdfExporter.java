import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Creates a payslip PDF for an employee using the OpenPDF library (lib/openpdf-1.3.30.jar).
 * Files are saved in the "payslips" folder, e.g. payslips/payslip_101.pdf
 */
public class PdfExporter {

    private static final String FOLDER = "payslips";

    private Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
    private Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
    private Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
    private Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

    /**
     * Saves the payslip as a PDF.
     * Returns the file path if it worked, or null if something went wrong.
     */
    public String exportPayslip(Employee employee) {
        new File(FOLDER).mkdirs();   // create the folder if it does not exist
        String filePath = FOLDER + File.separator + "payslip_" + employee.getId() + ".pdf";

        Document document = new Document(PageSize.A4);

        try (FileOutputStream out = new FileOutputStream(filePath)) {
            PdfWriter.getInstance(document, out);
            document.open();

            // ---------- Title ----------
            Paragraph title = new Paragraph("PAYSLIP", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            String month = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
            Paragraph subtitle = new Paragraph("Employee Payroll System  |  Pay Month: " + month, normalFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);

            // ---------- Employee details ----------
            document.add(new Paragraph("Employee Details", headingFont));
            PdfPTable details = createTable();
            addRow(details, "Employee ID", String.valueOf(employee.getId()), normalFont);
            addRow(details, "Name", employee.getName(), normalFont);
            addRow(details, "Department", employee.getDepartment(), normalFont);
            addRow(details, "Employee Type", employee.getType(), normalFont);
            document.add(details);

            // ---------- Salary details ----------
            document.add(new Paragraph("Salary Details", headingFont));
            PdfPTable salary = createTable();
            addRow(salary, "Basic Salary", money(employee.calculateSalary()), normalFont);
            addRow(salary, "Bonus", money(employee.getBonus()), normalFont);
            addRow(salary, "Gross Salary", money(employee.getGrossSalary()), normalFont);
            addRow(salary, "Tax", money(employee.getTax()), normalFont);
            addRow(salary, "NET SALARY", money(employee.getNetSalary()), boldFont);
            document.add(salary);

            // ---------- Footer ----------
            Paragraph footer = new Paragraph("This is a computer-generated payslip.", normalFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            document.add(footer);

            document.close();
            return filePath;

        } catch (DocumentException | IOException e) {
            System.out.println("Error: could not create PDF. " + e.getMessage());
            return null;
        }
    }

    /** A 2-column table (label | value) that fills the page width. */
    private PdfPTable createTable() {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.setSpacingAfter(20);
        return table;
    }

    private void addRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        PdfPCell valueCell = new PdfPCell(new Phrase(value, font));
        labelCell.setPadding(6);
        valueCell.setPadding(6);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private String money(double amount) {
        return String.format("%.2f", amount);
    }
}
