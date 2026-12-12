import java.util.ArrayList;

// Result of a meaning-based comparison: one score plus the sentence matches in both directions.
public class SemanticResult {

    private double score;
    private ArrayList<SentenceMatch> matchesA;   // for every sentence of A, its best match in B
    private ArrayList<SentenceMatch> matchesB;   // for every sentence of B, its best match in A

    public SemanticResult(double score, ArrayList<SentenceMatch> matchesA, ArrayList<SentenceMatch> matchesB) {
        this.score = score;
        this.matchesA = matchesA;
        this.matchesB = matchesB;
    }

    public double getScore() { return score; }

    public ArrayList<SentenceMatch> getMatchesA() { return matchesA; }

    public ArrayList<SentenceMatch> getMatchesB() { return matchesB; }
}
