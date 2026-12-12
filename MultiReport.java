import java.util.ArrayList;

// Result of checking many documents against each other (every pair once).
public class MultiReport {

    private ArrayList<Document> docs;
    private ArrayList<ArrayList<String>> sentences;
    private ArrayList<ComparisonReport> reports;

    // Constructor: saves the documents, their sentences and all pair reports.
    public MultiReport(ArrayList<Document> docs, ArrayList<ArrayList<String>> sentences,
                       ArrayList<ComparisonReport> reports) {
        this.docs = docs;
        this.sentences = sentences;
        this.reports = reports;
    }

    public ArrayList<ComparisonReport> getReports() {
        return reports;
    }

    // Returns the similarity of documents i and j (100 when i == j).
    public double scoreBetween(int i, int j) {
        if (i == j) {
            return 100;
        }
        for (ComparisonReport r : reports) {
            if ((r.getIndexA() == i && r.getIndexB() == j) || (r.getIndexA() == j && r.getIndexB() == i)) {
                return r.getSimilarity();
            }
        }
        return 0;
    }

    // Returns everything as JSON: documents (with sentences), pairs and a similarity matrix.
    public String toJson() {
        TextProcessor processor = new TextProcessor();
        StringBuilder sb = new StringBuilder("{\"docs\":[");
        for (int i = 0; i < docs.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append("{\"name\":").append(Json.quote(docs.get(i).getName()));
            sb.append(",\"words\":").append(processor.tokenize(docs.get(i).getText()).size());
            sb.append(",\"sentences\":[");
            ArrayList<String> list = sentences.get(i);
            for (int k = 0; k < list.size(); k++) {
                if (k > 0) {
                    sb.append(",");
                }
                sb.append(Json.quote(list.get(k)));
            }
            sb.append("]}");
        }
        sb.append("],\"pairs\":[");
        for (int i = 0; i < reports.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(reports.get(i).toDetailedJson());
        }
        sb.append("],\"matrix\":[");
        for (int i = 0; i < docs.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append("[");
            for (int j = 0; j < docs.size(); j++) {
                if (j > 0) {
                    sb.append(",");
                }
                sb.append(scoreBetween(i, j));
            }
            sb.append("]");
        }
        return sb.append("]}").toString();
    }
}
