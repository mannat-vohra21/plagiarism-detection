import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

// Knows which words mean the same thing. Reads groups of words from synonyms.txt.
// Every word in a group is turned into the first word of that group (its "concept").
public class SynonymDictionary {

    private HashMap<String, String> concepts = new HashMap<>();
    private TextProcessor processor = new TextProcessor();

    // Constructor: loads the groups from the given file (a missing file just means no synonyms).
    public SynonymDictionary(String fileName) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = reader.readLine()) != null) {
                addGroup(line);
            }
            System.out.println("Loaded " + concepts.size() + " words from " + fileName);
        } catch (IOException e) {
            System.out.println("Note: " + fileName + " not found, comparing without synonyms.");
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                // nothing more to do
            }
        }
    }

    // Adds one line such as "big, large, huge" (lines starting with # are comments).
    private void addGroup(String line) {
        line = line.trim();
        if (line.isEmpty() || line.startsWith("#")) {
            return;
        }
        String[] words = line.toLowerCase().split("[,\\s]+");
        String main = processor.stem(words[0]);
        for (String word : words) {
            String stem = processor.stem(word);
            if (!stem.isEmpty() && !concepts.containsKey(stem)) {
                concepts.put(stem, main);
            }
        }
    }

    // Returns the concept of a word stem (the stem itself if it has no synonyms).
    public String conceptOf(String stem) {
        return concepts.getOrDefault(stem, stem);
    }
}
