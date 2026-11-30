import java.io.File;
import java.io.FileWriter;
import java.io.IOException;


public class ReportWriter {

    private String fileName;

    
    public ReportWriter(String fileName) {
        this.fileName = fileName;
    }

    
    public ReportWriter() {
        this("report.csv");
    }

    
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
