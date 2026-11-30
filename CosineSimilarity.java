import java.util.HashMap;
import java.util.HashSet;

// Compares two documents using cosine similarity of their word counts.
public class CosineSimilarity implements Similarity {

    private TextProcessor processor = new TextProcessor();

    // Returns the cosine similarity of two documents as a percentage (0 to 100).
    public double calculate(Document a, Document b) {
        HashMap<String, Integer> freqA = processor.wordFrequency(processor.tokenize(a.getText()));
        HashMap<String, Integer> freqB = processor.wordFrequency(processor.tokenize(b.getText()));

        HashSet<String> allWords = new HashSet<>();
        allWords.addAll(freqA.keySet());
        allWords.addAll(freqB.keySet());

        double dot = 0;
        double sumA = 0;
        double sumB = 0;
        for (String word : allWords) {
            int x = freqA.getOrDefault(word, 0);
            int y = freqB.getOrDefault(word, 0);
            dot = dot + x * y;
            sumA = sumA + x * x;
            sumB = sumB + y * y;
        }

        if (sumA == 0 || sumB == 0) {
            return 0.0;
        }
        double cosine = dot / (Math.sqrt(sumA) * Math.sqrt(sumB));
        return cosine * 100;
    }
}
