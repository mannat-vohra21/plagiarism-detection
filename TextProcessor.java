import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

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

    // Very common words that carry no meaning of their own (the, is, of ...).
    private static final HashSet<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "an", "the", "and", "or", "but", "if", "so", "of", "to", "in", "on", "at", "by", "for",
        "with", "from", "into", "onto", "over", "under", "about", "as", "is", "am", "are", "was",
        "were", "be", "been", "being", "do", "does", "did", "have", "has", "had", "it", "its",
        "this", "that", "these", "those", "he", "she", "they", "we", "you", "i", "me", "him",
        "her", "them", "us", "my", "your", "his", "their", "our", "which", "who", "whom", "what",
        "there", "than", "then", "also", "very", "can", "could", "will", "would", "shall",
        "just", "such", "not", "no", "up", "out", "while", "when", "where", "both", "each"));

    // Cuts common endings (s, es, ed, ing, ly, ...) so that "programs" and "programming" match.
    public String stem(String word) {
        String s = word;
        int n = s.length();
        if (n <= 3) {
            return s;
        }
        if (s.endsWith("ies") && n > 4) {
            s = s.substring(0, n - 3) + "y";
        } else if (s.endsWith("ied") && n > 4) {
            s = s.substring(0, n - 3) + "y";
        } else if (s.endsWith("sses")) {
            s = s.substring(0, n - 2);
        } else if (s.endsWith("ing") && n - 3 >= 3) {
            s = removeDoubleLetter(s.substring(0, n - 3));
        } else if (s.endsWith("ed") && n - 2 >= 3) {
            s = removeDoubleLetter(s.substring(0, n - 2));
        } else if (s.endsWith("ly") && n - 2 >= 3) {
            s = s.substring(0, n - 2);
        } else if (n > 4 && (s.endsWith("ches") || s.endsWith("shes") || s.endsWith("xes"))) {
            s = s.substring(0, n - 2);
        } else if (s.endsWith("s") && !s.endsWith("ss") && !s.endsWith("us") && !s.endsWith("is")) {
            s = s.substring(0, n - 1);
        }
        if (s.length() > 3 && s.endsWith("e")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    // "programm" becomes "program", "runn" becomes "run" (but "fall" stays "fall").
    private String removeDoubleLetter(String s) {
        int n = s.length();
        if (n >= 2 && s.charAt(n - 1) == s.charAt(n - 2) && "lszfd".indexOf(s.charAt(n - 1)) < 0) {
            return s.substring(0, n - 1);
        }
        return s;
    }

    // Returns the stems of the meaningful words only (no stop words).
    public ArrayList<String> contentStems(String text) {
        ArrayList<String> stems = new ArrayList<>();
        for (String word : tokenize(text)) {
            if (!STOP_WORDS.contains(word)) {
                stems.add(stem(word));
            }
        }
        return stems;
    }
}
