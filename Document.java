// Stores the name and the text of one document.
public class Document {

    private String name;
    private String text;

    // Constructor: saves the name and text (a missing text becomes empty).
    public Document(String name, String text) {
        this.name = name;
        if (text == null) {
            text = "";
        }
        this.text = text;
    }

    // Returns the document name.
    public String getName() {
        return name;
    }

    // Returns the document text.
    public String getText() {
        return text;
    }
}
