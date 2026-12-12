import java.util.ArrayList;

// Checks the documents and creates reports (for two documents or for many).
public class SimilarityService {

    // Interface type: the "same words" measure. Default is CosineSimilarity.
    private Similarity similarity;
    private SemanticSimilarity semantic = new SemanticSimilarity();
    private TextProcessor processor = new TextProcessor();

    // Default constructor: uses cosine similarity for the exact-words score.
    public SimilarityService() {
        this.similarity = new CosineSimilarity();
    }

    // Constructor that lets the caller choose the exact-words similarity method.
    public SimilarityService(Similarity similarity) {
        this.similarity = similarity;
    }

    // Compares two documents and returns a report; throws if a document is empty.
    public ComparisonReport compare(Document a, Document b) throws EmptyDocumentException {
        checkNotEmpty(a);
        checkNotEmpty(b);
        double lexical = similarity.calculate(a, b);
        SemanticResult result = semantic.analyze(a, b);
        return new ComparisonReport(a.getName(), b.getName(), lexical, result);
    }

    // Compares every document with every other one (2 or more documents).
    public MultiReport compareAll(ArrayList<Document> docs) throws EmptyDocumentException {
        for (Document d : docs) {
            checkNotEmpty(d);
        }
        ArrayList<ArrayList<String>> sentences = new ArrayList<>();
        for (Document d : docs) {
            sentences.add(semantic.splitSentences(d.getText()));
        }
        ArrayList<ComparisonReport> reports = new ArrayList<>();
        for (int i = 0; i < docs.size(); i++) {
            for (int j = i + 1; j < docs.size(); j++) {
                ComparisonReport r = compare(docs.get(i), docs.get(j));
                r.setIndexes(i, j);
                reports.add(r);
            }
        }
        return new MultiReport(docs, sentences, reports);
    }

    // Throws EmptyDocumentException if the document has no words.
    private void checkNotEmpty(Document doc) throws EmptyDocumentException {
        if (processor.tokenize(doc.getText()).isEmpty()) {
            throw new EmptyDocumentException("Document '" + doc.getName() + "' is empty");
        }
    }
}
