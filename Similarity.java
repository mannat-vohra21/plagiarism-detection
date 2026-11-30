// Interface for any way of comparing two documents.
public interface Similarity {

    // Returns a similarity score from 0 to 100.
    double calculate(Document a, Document b);
}
