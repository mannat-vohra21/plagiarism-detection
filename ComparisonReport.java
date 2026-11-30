// Holds the result of comparing two documents and can print it as JSON or CSV.
public class ComparisonReport {

    private String docA;
    private String docB;
    private double similarity;
    private String verdict;

    // Constructor: rounds the score to 2 decimals and decides the verdict.
    public ComparisonReport(String docA, String docB, double similarity) {
        this.docA = docA;
        this.docB = docB;
        this.similarity = Math.round(similarity * 100.0) / 100.0;
        this.verdict = findVerdict(this.similarity);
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

    // Returns the name of the first document.
    public String getDocA() {
        return docA;
    }

    // Returns the name of the second document.
    public String getDocB() {
        return docB;
    }

    // Returns the rounded similarity percentage.
    public double getSimilarity() {
        return similarity;
    }

    // Returns the verdict text.
    public String getVerdict() {
        return verdict;
    }

    // Makes a text safe to put inside a JSON string (escapes \ and ").
    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Returns the report as a JSON string.
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"docA\":\"").append(escape(docA)).append("\",");
        sb.append("\"docB\":\"").append(escape(docB)).append("\",");
        sb.append("\"similarity\":").append(similarity).append(",");
        sb.append("\"verdict\":\"").append(verdict).append("\"}");
        return sb.toString();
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
