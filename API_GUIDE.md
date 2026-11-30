# API Guide for the Frontend

**URL:** POST http://localhost:8080/compare
**Body type:** application/x-www-form-urlencoded (NOT FormData / multipart, NOT JSON)
**Fields:** name1, text1, name2, text2
**CORS:** allowed for all origins

## Success (HTTP 200)
{"docA":"Doc A","docB":"Doc B","similarity":89.44,"verdict":"HIGH"}

## Error (HTTP 400 if a document is empty, 405 if not POST, 500 on server error)
{"error":"Document 'A' is empty"}

## JavaScript example
    const body = new URLSearchParams({ name1, text1, name2, text2 });
    const res = await fetch("http://localhost:8080/compare", { method: "POST", body });
    const data = await res.json();
    if (data.error) { /* show data.error */ } else { /* show data.similarity and data.verdict */ }
