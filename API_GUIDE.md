# API Guide for the Frontend

**Base URL:** http://localhost:8080
**Body type (POST):** application/x-www-form-urlencoded (NOT FormData / multipart, NOT JSON)
**CORS:** allowed for all origins

## GET /
Serves frontend/index.html.

## POST /compare   (two documents, same as before)
Fields: name1, text1, name2, text2

    {"docA":"A","docB":"B","similarity":100.0,"lexical":86.6,"semantic":100.0,"verdict":"HIGH"}

* `similarity` = final score (meaning based), `semantic` = same value
* `lexical` = score from exact word frequency only

## POST /analyze   (2 to 10 documents)
Fields: name1, text1, name2, text2, name3, text3 ... (numbered from 1, no gaps)

    {
      "docs":  [{"name":"A","words":10,"sentences":["...","..."]}, ...],
      "pairs": [{"a":0,"b":1,"docA":"A","docB":"B","similarity":70.82,"lexical":18.26,
                 "semantic":70.82,"verdict":"HIGH",
                 "matchesA":[[0,0,50.0,"PARAPHRASE"], ...],
                 "matchesB":[[0,0,50.0,"PARAPHRASE"], ...]}],
      "matrix": [[100.0,70.82,0.0],[70.82,100.0,0.0],[0.0,0.0,100.0]]
    }

Each match is `[sentenceIndex, matchedSentenceIndexInOtherDoc, score(0-100), type]`.
`type` is EXACT (same words), PARAPHRASE (same meaning) or NONE (index is -1).
`matchesA` lists the sentences of document `a`, `matchesB` those of document `b`.

## Errors
400 `{"error":"Document 'X' is empty"}`, 405 if not POST, 500 on server error.

## JavaScript example
    const body = new URLSearchParams({ name1, text1, name2, text2, name3, text3 });
    const res = await fetch("http://localhost:8080/analyze", { method: "POST", body });
    const data = await res.json();
