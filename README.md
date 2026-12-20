# Author History (Java)

`getAuthorHistory(String author)` returns a `List<String>` holding:

1. the author's `about` text from
   `https://jsonmock.hackerrank.com/api/article_users?username=<author>`
   (left out when it is null or empty), followed by
2. one entry for each of the author's articles from
   `https://jsonmock.hackerrank.com/api/articles?author=<author>`, across
   **every page** (`&page=1 … total_pages`):
   - `title` if it is set,
   - otherwise `story_title`,
   - otherwise the article is skipped.

## Project layout

```
src/AuthorHistory.java      the solution
```

## Local setup

Requirements: **JDK 8 or later**, plus the [Gson](https://github.com/google/gson)
jar for JSON parsing.

Clone the repository:

```bash
git clone https://github.com/CPKOTHa/author-history.git && cd author-history
```

Download Gson into `lib/`:

```bash
mkdir -p lib && curl -L -o lib/gson-2.11.0.jar https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar
```

Compile:

```bash
javac -cp lib/gson-2.11.0.jar -d out src/AuthorHistory.java
```

Query the live API for an author:

```bash
java -cp out:lib/gson-2.11.0.jar AuthorHistory epaga
```

On Windows, use `;` instead of `:` in `-cp`.

Good authors to try: `epaga` has an about text and 3 articles, and
`coloneltcb` has 14 articles over 2 pages, which exercises pagination.

## How it works

- `fetchAllPages` requests page 1, reads `total_pages`, and keeps requesting
  `&page=2`, `&page=3`, … until it has every page. If `total_pages` is 0,
  it stops after page 1.
- `text` returns a field's value, or `null` when it is missing, null or
  empty, so the title rule is just "title, else story_title, else skip".

## Known limitations

- Pages are fetched one at a time, with no retries. A network error or
  non-200 response throws an `IOException` instead of returning partial
  results.
- A whitespace-only `about`, `title` or `story_title` is treated as empty.
- If the user query returns several records, each non-empty `about` is added.
  Usernames are expected to be unique.
- No automated tests are included. The code was checked by running it
  against the live API (`epaga`: 4 lines, `coloneltcb`: 15 lines across 2 pages).