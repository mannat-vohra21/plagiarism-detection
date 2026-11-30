import java.util.ArrayList;
import java.util.HashMap;

// Cleans text, splits it into words and counts how often each word appears.
public class TextProcessor {

    // Makes text lowercase and replaces punctuation with spaces, keeping letters and digits.
    public String clean(String text) {
        String lower = text.toLowerCase();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                result.append(c);
            } else {
                result.append(' ');   // punctuation and spaces become a space
            }
        }
        return result.toString();
    }

    // Cleans the text and returns all its words in an ArrayList.
    public ArrayList<String> tokenize(String text) {
        String cleaned = clean(text);
        String[] parts = cleaned.split(" ");
        ArrayList<String> words = new ArrayList<>();
        for (String part : parts) {
            if (!part.isEmpty()) {
                words.add(part);
            }
        }
        return words;
    }

    // Counts each word and returns a HashMap of word -> count.
    public HashMap<String, Integer> wordFrequency(ArrayList<String> words) {
        HashMap<String, Integer> frequency = new HashMap<>();
        for (String word : words) {
            Integer count = frequency.getOrDefault(word, 0);
            frequency.put(word, count + 1);
        }
        return frequency;
    }
}
