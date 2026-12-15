# PlagiScan Test Document

**Project:** PlagiScan, plagiarism detection by word frequency and meaning
**Test date:** 15 December 2026
**Environment:** OpenJDK 21 on Linux, sources compiled from scratch

## Contents

- Introduction, scope and approach
- Setup
- Console, API, accuracy, robustness and web page tests
- Unit tests
- Requirement coverage
- Defect report
- Summary and conclusion

## Introduction

PlagiScan compares two to ten text documents and reports two scores. **Same words** is the cosine similarity of word counts. The **final score** matches sentences by meaning, using word stems and the groups in `synonyms.txt`. The verdict is LOW up to 40, MODERATE above 40 and HIGH above 70.

This document records how the project was tested, what passed and what needs fixing.

### Objectives

1. Confirm that the console app, API and web page do what `README.md` and `API_GUIDE.md` describe.
2. Check how accurately copied and reworded text is detected.
3. Find out how the program behaves with empty, unusual or invalid input.
4. Record defects with their causes and suggested fixes.

### Scope

In scope are the Java classes, the two POST endpoints, the console program, CSV reporting and the web page. Not covered: browsers and operating systems other than the one above, many simultaneous users, and security testing beyond the input cases listed.

### Approach

| Level | What is tested | How |
|-------|----------------|-----|
| Unit | Single methods | Temporary Java harness (not part of the project) |
| System | Console program | Commands on the sample files |
| Interface | HTTP API | Requests to the running server |
| Accuracy | Scoring quality | Hand-written sentence pairs |
| User interface | Web page | Manual checklist (not yet run) |

**Status:** `PASS` = behaves as intended, `FAIL` = defect, `LIMIT` = limitation of the method, `NOT RUN` = needs a manual check.

### Test data

| File | Content | Used for |
|------|---------|----------|
| `d1.txt`, `d2.txt` | Two wordings of a sentence about Java | Near-copy |
| `d3.txt`, `d4.txt` | A cat; quantum physics | Unrelated text |
| `empty.txt` | Nothing | Error handling |
| `samples/climate_a.txt`, `climate_b.txt` | Same ideas, different words | Paraphrase |
| `samples/sports.txt` | Football match | Unrelated text |

## 1. Setup

Run every command from the project folder.

```bash
javac *.java
java Server        # only for sections 3 to 5; leave it running in a second terminal
```

The console app and server **append to `report.csv`**. Back it up first if you want to keep it.

## 2. Console tests

| ID | Command | Expected (Same words / Final / Verdict) | Status |
|----|---------|------------------------------------------|--------|
| C01 | `java ConsoleTest d1.txt d2.txt` | 89.44 / 100.0 / HIGH | PASS |
| C02 | `java ConsoleTest d3.txt d4.txt` | 0.0 / 0.0 / LOW | PASS |
| C03 | `java ConsoleTest d1.txt d1.txt` | 100.0 / 100.0 / HIGH | PASS |
| C04 | `java ConsoleTest samples/climate_a.txt samples/climate_b.txt` | 38.59 / 85.59 / HIGH | PASS |
| C05 | `java ConsoleTest samples/climate_a.txt samples/sports.txt` | 19.45 / 0.0 / LOW | PASS |
| C06 | `java ConsoleTest samples/climate_b.txt samples/sports.txt` | 27.52 / 0.0 / LOW | PASS |
| C07 | `java ConsoleTest d1.txt empty.txt` | `Error: Document 'empty.txt' is empty` | PASS |
| C08 | `java ConsoleTest d1.txt nope.txt` | `Error: nope.txt (No such file or directory)` | PASS |
| C09 | `java ConsoleTest d1.txt` | Usage message | PASS |

## 3. API tests

Template for two documents:

```bash
curl -i http://localhost:8080/compare \
  --data-urlencode "name1=A" --data-urlencode "text1=FIRST TEXT" \
  --data-urlencode "name2=B" --data-urlencode "text2=SECOND TEXT"
```

| ID | Request | Expected | Status |
|----|---------|----------|--------|
| A01 | `/compare` with the two climate samples | 200, lexical 38.59, similarity 85.59, HIGH | PASS |
| A02 | `/analyze` with the two climate samples | 200, three PARAPHRASE matches each way, matrix 85.59 | PASS |
| A03 | `Hello, World! Java rocks.` vs `hello world java rocks` | 100.0 (case and punctuation ignored) | PASS |
| A04 | `text1` empty, or only `!!! ???` | 400, `Document 'A' is empty` | PASS |
| A05 | `text2` field missing | 400 | PASS |
| A06 | `GET /compare` | 405, `Use POST` | PASS |
| A07 | `OPTIONS /compare` | 204 | PASS |
| A08 | `/analyze` with one document | 400, asks for at least two | PASS |
| A09 | `/analyze` with 10 documents | 200, 10 documents returned | PASS |
| A10 | `GET /` | 200, web page | PASS |
| A11 | `GET /nothing` | 404 | PASS |
| A12 | Two identical texts of 2,000 sentences (about 110 KB each) | 200 (took 0.9 s) | PASS |
| A13 | `/analyze` with 11 documents | Error naming the 10-document limit. **Actual:** 200, the 11th is silently dropped | FAIL |
| A14 | `/analyze` with `text1`, `text2`, `text4` | Error about the gap. **Actual:** 200, `text4` is silently dropped | FAIL |
| A15 | `curl -i localhost:8080/compare -d "text1=%zz&text2=hi"` | 400. **Actual:** connection closes with no response | FAIL |
| A16 | `name2` containing a line break followed by `fake,fake,100,HIGH` | One CSV row. **Actual:** the name spills onto a second line of `report.csv` | FAIL |
| A17 | `name1` = `=1+1` | Stored as plain text. **Actual:** written unescaped, so spreadsheet programs may run it as a formula | FAIL |

## 4. Matching accuracy

| ID | Text A | Text B | Ideal | Actual final score | Status |
|----|--------|--------|-------|--------------------|--------|
| M01 | The vaccine is safe for children. | The vaccine is **not** safe for children. | Clearly below 100 | 100.0 | FAIL |
| M02 | The dog bit the man. | The man bit the dog. | Below 100 | 100.0 | LIMIT |
| M03 | it is the | it is the | 100 | 0.0 (same words shows 100.0) | FAIL |
| M04 | की | का | Low | 100.0 | FAIL |
| M05 | The physician examined the infant. | The medic checked the newborn. | High | 66.67, MODERATE | LIMIT |
| M06 | भारत एक महान देश है | (same text) | 100 | 100.0 | PASS |

Why these happen:

- **M01:** `not` and `no` are in the stop word list in `TextProcessor`, so negation is discarded.
- **M02:** sentences are compared as bags of words, so order is ignored.
- **M03:** only stop words remain, leaving nothing to compare by meaning.
- **M04:** `clean()` treats Hindi vowel signs as punctuation, so both words reduce to `क`.
- **M05:** the dictionary does not link all of these words.

## 5. Robustness checks

| ID | Check | Expected | Status |
|----|-------|----------|--------|
| V01 | Score 40.0 / 40.01 | LOW / MODERATE | PASS |
| V02 | Score 70.0 / 70.01 | MODERATE / HIGH | PASS |
| F01 | Run `java -cp <project-folder> ConsoleTest <climate files>` from another folder | 85.59. **Actual:** 10.26, LOW, because `synonyms.txt` is looked up in the current folder (only a note is printed) | FAIL |
| F02 | Compare a file with two unpunctuated paragraphs, separated by a blank line, in console and web | Same sentence split. **Actual:** the console joins lines with spaces and loses the paragraph break; the API keeps it | FAIL |

For F02, `Big dogs run fast` / blank line / `Cats sleep all day`, compared with `Big dogs run fast.`, scored 75.0 through the API. The joined form scored 70.71.

## 6. Web page (manual)

These have not been run in a browser.

| ID | Steps | Expected | Status |
|----|-------|----------|--------|
| W01 | Open `http://localhost:8080` | Status shows "Server connected" | NOT RUN |
| W02 | Click **Load an example**, then **Check 4 documents** | Matrix, 6 ranked pairs and side-by-side view appear | NOT RUN |
| W03 | Click a highlighted sentence | Its match is highlighted and described below | NOT RUN |
| W04 | Click **Check documents** with one document blank | Message says which document has no text | NOT RUN |
| W05 | Add documents up to 10 | **Add a document** becomes disabled | NOT RUN |
| W06 | Drop several `.txt` files on the upload area | Blank documents are filled first, named after the files | NOT RUN |
| W07 | Upload more files than there are free places | A warning appears (code suggests extras are dropped silently) | NOT RUN |
| W08 | Use `<script>alert(1)</script>` as a name and as text | Shown as plain text, nothing runs | NOT RUN |
| W09 | Stop the server, then click **Check documents** | "Could not reach the server" message | NOT RUN |
| W10 | Click **Clear all** | Two blank documents, results hidden | NOT RUN |

## 7. Unit tests

| ID | Method and input | Expected | Actual | Status |
|----|------------------|----------|--------|--------|
| U01 | `clean("Hello, World! 42")` | Lowercase, punctuation as spaces | `hello  world  42` | PASS |
| U02 | `tokenize("  Java,  java... JAVA ")` | Three `java` | `[java, java, java]` | PASS |
| U03 | `tokenize("?!")` | Empty list | `[]` | PASS |
| U04 | `wordFrequency` of `a b a` | a=2, b=1 | `{a=2, b=1}` | PASS |
| U05 | `stem`: programs, programming | program | program | PASS |
| U06 | `stem`: running, falling | run, fall | run, fall | PASS |
| U07 | `stem`: stories, studied | story, study | story, study | PASS |
| U08 | `stem`: classes, boxes | class, box | class, box | PASS |
| U09 | `stem`: bus, this, glass | Unchanged | Unchanged | PASS |
| U10 | `stem`: used | Same stem as `use` | `used` | FAIL |
| U11 | `contentStems("The dogs are not in the house")` | Stop words removed | `[dog, hous]` | PASS |
| U12 | `conceptOf`: large, huge, danger, rapid | big, big, threat, fast | As expected | PASS |
| U13 | Dictionary with a missing file | Note printed, no crash | As expected | PASS |
| U14 | `splitSentences` on `. ! ?` and a blank line | Four sentences | Four sentences | PASS |
| U15 | `splitSentences("Dr. Rao paid 3.5 rupees.")` | One sentence | `Dr.` split off | LIMIT |
| U16 | `Json.quote` with quote, backslash, newline, tab | All escaped | All escaped | PASS |
| U17 | Cosine of `a b` and `a c` | 50 | 50 (rounded) | PASS |
| U18 | Cosine with one empty document | 0 | 0.0 | PASS |
| U19 | `Document` with `null` text | Empty string | Empty string | PASS |
| U20 | `toCsv` with a comma in a name | Comma replaced | `a 1,b,50.0,MODERATE` | PASS |
| U21 | `ReportWriter`, two reports to a new file | One header, two rows | As expected | PASS |

## 8. Requirement coverage

| Requirement | Tests | Result |
|-------------|-------|--------|
| Compare two or more documents | C01 to C06, A01, A02, A09 | Met |
| Limit of 2 to 10 documents | A08, A09, A13, A14, W05 | Partly met |
| Exact-word score | C01, U17, U18 | Met |
| Detect reworded text | C04, A02, M05 | Met for listed synonyms |
| Verdict bands | V01, V02 | Met |
| Reject empty documents | C07, A04, A05 | Met |
| Save results to CSV | U20, U21, A16, A17 | Partly met |
| Web page and highlighting | W01 to W10 | Not yet verified |

## 9. Defect report

Severity: **High** gives a wrong result, **Medium** loses or corrupts data or fails without a clear message, **Low** has a minor effect.

| No. | Test | Defect | Severity | Suggested fix |
|-----|------|--------|----------|---------------|
| D01 | M01 | Negation is ignored | High | Keep `not` and `no`; penalise one-sided negation |
| D02 | M04 | Hindi vowel signs are removed | High | Keep combining marks in `clean()` |
| D03 | F01 | Scores change with the current folder | High | Locate `synonyms.txt` reliably or stop with an error |
| D04 | A13 | 11th document silently dropped | Medium | Return 400 with the limit |
| D05 | A14 | Gap in numbering drops documents | Medium | Return 400 |
| D06 | A15 | Bad encoding gets no response | Medium | Catch the decoding error and return 400 |
| D07 | A16 | Line break in a name splits a CSV row | Medium | Quote CSV fields |
| D08 | A17 | Formula text written to CSV | Medium | Prefix values starting with `= + - @` |
| D09 | F02 | Console loses paragraph breaks | Medium | Keep newlines when reading files |
| D10 | M03 | Identical stop-word text scores 0 | Low | Fall back to the exact-word score |
| D11 | U10 | `used` does not match `use` | Low | Extend the stemming rules |

**Suggested order:** D01 to D03 first, since they change scores, then D04 to D09, then D10 and D11. Rerun all tests after each fix.

## 10. Summary

| Group | Total | PASS | FAIL | LIMIT | NOT RUN |
|-------|-------|------|------|-------|---------|
| Console | 9 | 9 | 0 | 0 | 0 |
| API | 17 | 12 | 5 | 0 | 0 |
| Accuracy | 6 | 1 | 3 | 2 | 0 |
| Robustness | 4 | 2 | 2 | 0 | 0 |
| Web page | 10 | 0 | 0 | 0 | 10 |
| Unit | 21 | 19 | 1 | 1 | 0 |
| **Total** | **67** | **43** | **11** | **3** | **10** |

## 11. Conclusion

The main functions work: copied and reworded sample text is detected, unrelated text scores 0 on meaning and empty documents are rejected. The project needs fixes for negation, Hindi text and the dictionary location before its scores can be relied on in those cases. The web page still needs a manual test.

### Future improvements

- Add the unit tests to the project so they can be rerun automatically.
- Expand `synonyms.txt`.
- Take word order into account.
- Support PDF and Word uploads.
