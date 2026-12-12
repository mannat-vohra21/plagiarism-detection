import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

// Reads two or more text files from the command line and prints how similar they are.
public class ConsoleTest {

    // Starts the program: java ConsoleTest file1.txt file2.txt [file3.txt ...]
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java ConsoleTest file1.txt file2.txt [file3.txt ...]");
            return;
        }
        try {
            ArrayList<Document> docs = new ArrayList<>();
            for (String path : args) {
                docs.add(readFile(path));
            }
            SimilarityService service = new SimilarityService();
            ReportWriter writer = new ReportWriter();
            MultiReport multi = service.compareAll(docs);
            for (ComparisonReport report : multi.getReports()) {
                printReport(report);
                writer.addReport(report);
            }
        } catch (FileNotFoundException | EmptyDocumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    // Reads a whole text file and returns it as a Document.
    private static Document readFile(String path) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(path));
        StringBuilder text = new StringBuilder();
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append(" ");
            }
        } finally {
            reader.close();
        }
        return new Document(path, text.toString());
    }

    // Prints the report on the screen.
    private static void printReport(ComparisonReport report) {
        System.out.println("Document A     : " + report.getDocA());
        System.out.println("Document B     : " + report.getDocB());
        System.out.println("Same words     : " + report.getLexical() + "%");
        System.out.println("Similarity     : " + report.getSimilarity() + "%   (words + meaning)");
        System.out.println("Verdict        : " + report.getVerdict());
        System.out.println();
    }
}
