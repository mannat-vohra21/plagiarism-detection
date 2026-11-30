import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

// Reads two text files from the command line and prints how similar they are.
public class ConsoleTest {

    // Starts the program: java ConsoleTest file1.txt file2.txt
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java ConsoleTest file1.txt file2.txt");
            return;
        }
        try {
            Document a = readFile(args[0]);
            Document b = readFile(args[1]);
            SimilarityService service = new SimilarityService();
            ComparisonReport report = service.compare(a, b);
            printReport(report);
            new ReportWriter().addReport(report);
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
        System.out.println("Document A : " + report.getDocA());
        System.out.println("Document B : " + report.getDocB());
        System.out.println("Similarity : " + report.getSimilarity() + "%");
        System.out.println("Verdict    : " + report.getVerdict());
    }
}
