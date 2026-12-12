import java.util.ArrayList;
import java.util.HashMap;

// Compares documents by MEANING, not only by identical words.
// Idea: split both documents into sentences, turn every word into its "concept"
// (so "big" and "large" become the same thing), then find for each sentence the
// best matching sentence in the other document.
public class SemanticSimilarity implements Similarity {

    private static final double MIN_COUNTED = 0.30;     // weaker matches are treated as noise
    private static final double MIN_PARAPHRASE = 0.45;  // from here a sentence counts as "same meaning"
    private static final double SAME_WORDS = 0.85;      // above this the wording is almost identical

    private TextProcessor processor = new TextProcessor();
    private SynonymDictionary dictionary;

    // One sentence, prepared for comparing.
    private class Sentence {
        HashMap<String, Integer> stems = new HashMap<>();     // word stems  (exact wording)
        HashMap<String, Integer> concepts = new HashMap<>();  // concepts    (meaning)
        int weight = 0;                                       // number of meaningful words
    }

    // Default constructor: reads synonyms.txt from the current folder.
    public SemanticSimilarity() {
        this(new SynonymDictionary("synonyms.txt"));
    }

    // Constructor that lets the caller choose the synonym dictionary.
    public SemanticSimilarity(SynonymDictionary dictionary) {
        this.dictionary = dictionary;
    }

    // Splits text into sentences (at . ! ? and at blank lines).
    public ArrayList<String> splitSentences(String text) {
        ArrayList<String> sentences = new ArrayList<>();
        for (String part : text.split("(?<=[.!?])\\s+|\\n\\s*\\n")) {
            String sentence = part.trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
        }
        return sentences;
    }

    // Interface method: returns the meaning-based similarity (0 to 100).
    public double calculate(Document a, Document b) {
        return analyze(a, b).getScore();
    }

    // Compares two documents and returns the score with the sentence matches.
    public SemanticResult analyze(Document a, Document b) {
        ArrayList<Sentence> sa = prepare(splitSentences(a.getText()));
        ArrayList<Sentence> sb = prepare(splitSentences(b.getText()));

        ArrayList<SentenceMatch> matchesA = new ArrayList<>();
        ArrayList<SentenceMatch> matchesB = new ArrayList<>();
        double aToB = directional(sa, sb, matchesA);
        double bToA = directional(sb, sa, matchesB);
        double aligned = (aToB + bToA) / 2;

        // Also compare the documents as a whole, in case sentences were split or joined.
        double whole = cosine(total(sa), total(sb));

        return new SemanticResult(Math.max(aligned, whole) * 100, matchesA, matchesB);
    }

    // Turns every sentence text into a Sentence object.
    private ArrayList<Sentence> prepare(ArrayList<String> texts) {
        ArrayList<Sentence> list = new ArrayList<>();
        for (String text : texts) {
            Sentence s = new Sentence();
            for (String stem : processor.contentStems(text)) {
                s.stems.merge(stem, 1, Integer::sum);
                s.concepts.merge(dictionary.conceptOf(stem), 1, Integer::sum);
                s.weight++;
            }
            list.add(s);
        }
        return list;
    }

    // For every sentence in "from", finds its best match in "to".
    // Returns the average match strength, where longer sentences count more.
    private double directional(ArrayList<Sentence> from, ArrayList<Sentence> to, ArrayList<SentenceMatch> matches) {
        double totalWeight = 0;
        double gained = 0;
        for (int i = 0; i < from.size(); i++) {
            Sentence s = from.get(i);
            int bestIndex = -1;
            double best = 0;
            for (int j = 0; j < to.size(); j++) {
                double c = sentenceSimilarity(s, to.get(j));
                if (c > best) {
                    best = c;
                    bestIndex = j;
                }
            }
            String type = "NONE";
            if (best >= MIN_PARAPHRASE) {
                double sameWords = cosine(s.stems, to.get(bestIndex).stems);
                type = sameWords >= SAME_WORDS ? "EXACT" : "PARAPHRASE";
            }
            if (type.equals("NONE")) {
                bestIndex = -1;
            }
            matches.add(new SentenceMatch(i, bestIndex, best * 100, type));

            totalWeight += s.weight;
            if (best >= MIN_COUNTED) {
                gained += s.weight * best;
            }
        }
        return totalWeight == 0 ? 0 : gained / totalWeight;
    }

    // Similarity of two sentences (0 to 1). Very short sentences are trusted less.
    private double sentenceSimilarity(Sentence x, Sentence y) {
        double c = cosine(x.concepts, y.concepts);
        if (Math.min(x.weight, y.weight) < 2) {
            c = c * 0.6;
        }
        return c;
    }

    // Adds up the concepts of all sentences of one document.
    private HashMap<String, Integer> total(ArrayList<Sentence> sentences) {
        HashMap<String, Integer> all = new HashMap<>();
        for (Sentence s : sentences) {
            for (String key : s.concepts.keySet()) {
                all.merge(key, s.concepts.get(key), Integer::sum);
            }
        }
        return all;
    }

    // Cosine similarity of two word-count maps (0 to 1).
    private double cosine(HashMap<String, Integer> x, HashMap<String, Integer> y) {
        double dot = 0;
        double sumX = 0;
        double sumY = 0;
        for (String key : x.keySet()) {
            int a = x.get(key);
            sumX += a * a;
            dot += a * y.getOrDefault(key, 0);
        }
        for (int b : y.values()) {
            sumY += b * b;
        }
        if (sumX == 0 || sumY == 0) {
            return 0;
        }
        return dot / (Math.sqrt(sumX) * Math.sqrt(sumY));
    }
}
