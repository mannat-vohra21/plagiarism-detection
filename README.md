# Plagiarism Detection Using Word Frequency (Evaluation 1)

Compares two text documents using word frequency and cosine similarity.
Verdict: LOW (up to 40), MODERATE (above 40), HIGH (above 70).

## Compile (Windows, inside this folder)
    javac *.java

## Run the console test
    java ConsoleTest d1.txt d2.txt

## Run the server (port 8080)
    java Server

## Test the server with curl (Windows cmd)
    curl -X POST http://localhost:8080/compare -d "name1=A&text1=The cat sat on the mat&name2=B&text2=The cat sat on a mat"

## Files
Document, EmptyDocumentException, TextProcessor, Similarity, CosineSimilarity,
ComparisonReport, SimilarityService, ReportWriter, ConsoleTest, Server.
Test files: d1.txt d2.txt (HIGH), d3.txt d4.txt (LOW), empty.txt (error).
Every comparison is added to report.csv.

## Frontend
Open `frontend/index.html` in your browser (double-click is fine) while `java Server` is running.
Paste text or upload .txt files for both documents and click Compare.
If your server uses a different port, change `API_URL` at the top of the script in index.html.
