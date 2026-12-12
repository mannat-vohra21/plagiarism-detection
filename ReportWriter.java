import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// Adds each comparison result as one line in a CSV file.
public class ReportWriter {

    private String fileName;

    // Constructor: chooses the CSV file name.
    public ReportWriter(String fileName) {
        this.fileName = fileName;
    }

    // Default constructor: uses report.csv.
    public ReportWriter() {
        this("report.csv");
    }

    // Appends one report line to the file (writes a header line if the file is new).
    public void addReport(ComparisonReport report) {
        File file = new File(fileName);
        boolean isNew = !file.exists() || file.length() == 0;
        FileWriter writer = null;
        try {
            writer = new FileWriter(fileName, true);
            if (isNew) {
                writer.write("docA,docB,similarity,verdict" + System.lineSeparator());
            }
            writer.write(report.toCsv() + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Could not write " + fileName + ": " + e.getMessage());
        } finally {
            closeWriter(writer);
        }
    }

    // Closes the writer safely.
    private void closeWriter(FileWriter writer) {
        try {
            if (writer != null) {
                writer.close();
            }
        } catch (IOException e) {
            System.out.println("Could not close " + fileName);
        }
    }
}
