// Checks the documents and uses a Similarity object to create a report.
public class SimilarityService {

    // Interface type: it can hold CosineSimilarity or any other Similarity class.
    private Similarity similarity;
    private TextProcessor processor = new TextProcessor();

    // Default constructor: uses cosine similarity.
    public SimilarityService() {
        this.similarity = new CosineSimilarity();
    }

    // Constructor that lets the caller choose the similarity method.
    public SimilarityService(Similarity similarity) {
        this.similarity = similarity;
    }

    // Compares two documents and returns a report; throws if a document is empty.
    public ComparisonReport compare(Document a, Document b) throws EmptyDocumentException {
        checkNotEmpty(a);
        checkNotEmpty(b);
        double score = similarity.calculate(a, b);
        return new ComparisonReport(a.getName(), b.getName(), score);
    }

    // Throws EmptyDocumentException if the document has no words.
    private void checkNotEmpty(Document doc) throws EmptyDocumentException {
        if (processor.tokenize(doc.getText()).isEmpty()) {
            throw new EmptyDocumentException("Document '" + doc.getName() + "' is empty");
        }
    }
}
