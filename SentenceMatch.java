// Says which sentence of the other document matches best with one sentence.
public class SentenceMatch {

    private int from;        // sentence number in this document
    private int to;          // best matching sentence number in the other document (-1 if none)
    private double score;    // match strength, 0 to 100
    private String type;     // EXACT (same words), PARAPHRASE (same meaning) or NONE

    // Constructor: saves the values (score is rounded to 1 decimal).
    public SentenceMatch(int from, int to, double score, String type) {
        this.from = from;
        this.to = to;
        this.score = Math.round(score * 10.0) / 10.0;
        this.type = type;
    }

    public int getFrom() { return from; }

    public int getTo() { return to; }

    public double getScore() { return score; }

    public String getType() { return type; }

    // Returns the match as a short JSON array: [from,to,score,"TYPE"].
    public String toJson() {
        return "[" + from + "," + to + "," + score + ",\"" + type + "\"]";
    }
}
