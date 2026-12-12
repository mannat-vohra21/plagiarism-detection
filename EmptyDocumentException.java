// Custom exception that is thrown when a document has no words.
public class EmptyDocumentException extends Exception {

    // Constructor: passes the error message to the Exception class.
    public EmptyDocumentException(String message) {
        super(message);
    }
}
