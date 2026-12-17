import java.util.ArrayList;

// Holds the result of comparing two documents and can print it as JSON or CSV.
public class ComparisonReport {

    private String docA;
    private String docB;
    private double similarity;   // final score: how much of the MEANING is shared
    private double lexical;      // score using the exact words only
    private double semantic;     // score using meaning (same as similarity)
    private String verdict;
    private ArrayList<SentenceMatch> matchesA = new ArrayList<>();
    private ArrayList<SentenceMatch> matchesB = new ArrayList<>();
    private int indexA = -1;     // position of the documents in a multi-document check
    private int indexB = -1;

    // Constructor: rounds the score to 2 decimals and decides the verdict.
    public ComparisonReport(String docA, String docB, double similarity) {
        this.docA = docA;
        this.docB = docB;
        this.similarity = round(similarity);
        this.lexical = this.similarity;
        this.semantic = this.similarity;
        this.verdict = findVerdict(this.similarity);
    }

    // Constructor used by the meaning-based comparison.
    public ComparisonReport(String docA, String docB, double lexical, SemanticResult result) {
        this(docA, docB, result.getScore());
        this.lexical = round(lexical);
        this.matchesA = result.getMatchesA();
        this.matchesB = result.getMatchesB();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // Returns LOW (up to 40), MODERATE (above 40) or HIGH (above 70).
    private String findVerdict(double score) {
        if (score > 70) {
            return "HIGH";
        } else if (score > 40) {
            return "MODERATE";
        } else {
            return "LOW";
        }
    }

    public String getDocA() { return docA; }

    public String getDocB() { return docB; }

    public double getSimilarity() { return similarity; }

    public double getLexical() { return lexical; }

    public String getVerdict() { return verdict; }

    public int getIndexA() { return indexA; }

    public int getIndexB() { return indexB; }

    // Remembers which two documents (by position) this report is about.
    public void setIndexes(int a, int b) {
        this.indexA = a;
        this.indexB = b;
    }

    // Returns the short report as a JSON string (used by /compare).
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"docA\":").append(Json.quote(docA)).append(",");
        sb.append("\"docB\":").append(Json.quote(docB)).append(",");
        sb.append("\"similarity\":").append(similarity).append(",");
        sb.append("\"lexical\":").append(lexical).append(",");
        sb.append("\"semantic\":").append(semantic).append(",");
        sb.append("\"verdict\":\"").append(verdict).append("\"}");
        return sb.toString();
    }

    // Returns the report with the sentence matches (used by /analyze).
    public String toDetailedJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"a\":").append(indexA).append(",\"b\":").append(indexB).append(",");
        sb.append("\"docA\":").append(Json.quote(docA)).append(",");
        sb.append("\"docB\":").append(Json.quote(docB)).append(",");
        sb.append("\"similarity\":").append(similarity).append(",");
        sb.append("\"lexical\":").append(lexical).append(",");
        sb.append("\"semantic\":").append(semantic).append(",");
        sb.append("\"verdict\":\"").append(verdict).append("\",");
        sb.append("\"matchesA\":").append(matchesToJson(matchesA)).append(",");
        sb.append("\"matchesB\":").append(matchesToJson(matchesB)).append("}");
        return sb.toString();
    }

    private String matchesToJson(ArrayList<SentenceMatch> matches) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < matches.size(); i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(matches.get(i).toJson());
        }
        return sb.append("]").toString();
    }

    // Returns the report as one CSV line (commas inside names become spaces).
    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append(docA.replace(",", " ")).append(",");
        sb.append(docB.replace(",", " ")).append(",");
        sb.append(similarity).append(",");
        sb.append(verdict);
        return sb.toString();
    }
}
//hello
//hy