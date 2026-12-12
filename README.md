# PlagiScan: Plagiarism Detection (word frequency + meaning)

Compares **two or more** text documents. It reports two scores:

* **Same words**: cosine similarity of word counts (your original method).
* **Final score**: also understands *meaning*. Sentences that say the same thing with
  different words ("big" / "large", "danger" / "threat") are matched and counted.

Verdict (on the final score): LOW (up to 40), MODERATE (above 40), HIGH (above 70).

## Compile (inside this folder)
    javac *.java

## Run the web app (port 8080)
    java Server
Then open **http://localhost:8080** in your browser.
(Opening `frontend/index.html` by double-click also works while the server is running.)

In the page: add 2 to 10 documents (paste text or choose/drop .txt files), click **Check documents**.
You get a similarity matrix, a ranked list of pairs, and a side-by-side view where
sentences are highlighted: pink = same words, yellow = different words but same meaning.
Hover or click a highlighted sentence to see its match in the other document.

## Run from the console
    java ConsoleTest d1.txt d2.txt
    java ConsoleTest samples/climate_a.txt samples/climate_b.txt samples/sports.txt

## How the meaning match works
1. Each document is split into sentences.
2. Stop words (the, is, of ...) are removed and words are reduced to their stem
   (programs, programming -> program).
3. Words are replaced by their "concept" using **synonyms.txt**
   (big, large, huge -> big).
4. Each sentence is matched with its best sentence in the other document (cosine similarity
   of concepts). Longer sentences count more. The result is the average of A->B and B->A.

**To improve accuracy, add groups to `synonyms.txt`** (one group per line, comma separated).
The matcher only knows words that are in that file. It is a dictionary-based approach,
not a trained language model, so very free rewording with unlisted words will score lower.

## Files
Document, EmptyDocumentException, TextProcessor, Similarity, CosineSimilarity,
SynonymDictionary, SemanticSimilarity, SemanticResult, SentenceMatch,
ComparisonReport, MultiReport, SimilarityService, ReportWriter, Json,
ConsoleTest, Server, synonyms.txt.
Test files: d1.txt d2.txt, d3.txt d4.txt, empty.txt (error), samples/ (paraphrase demo).
Every pair compared is added to report.csv (docA,docB,similarity,verdict).
