import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AuthorHistory {

    static final String BASE_URL = "https://jsonmock.hackerrank.com/api";

    /** Does an HTTP GET. Tests replace it with canned responses. */
    interface HttpFetcher {
        String get(String url) throws IOException;
    }

    public static List<String> getAuthorHistory(String author) throws IOException {
        return getAuthorHistory(author, AuthorHistory::httpGet);
    }

    static List<String> getAuthorHistory(String author, HttpFetcher fetcher) throws IOException {
        List<String> history = new ArrayList<>();
        String name = URLEncoder.encode(author, "UTF-8");

        // Author's "about" text, if it is not empty.
        for (JsonObject user : fetchAllPages(fetcher, BASE_URL + "/article_users?username=" + name)) {
            String about = text(user, "about");
            if (about != null) {
                history.add(about);
            }
        }

        // Each article's title, else its story_title, else nothing.
        for (JsonObject article : fetchAllPages(fetcher, BASE_URL + "/articles?author=" + name)) {
            String title = text(article, "title");
            if (title == null) {
                title = text(article, "story_title");
            }
            if (title != null) {
                history.add(title);
            }
        }

        return history;
    }

    /** Fetches page 1, 2, ... up to total_pages and returns every record in "data". */
    static List<JsonObject> fetchAllPages(HttpFetcher fetcher, String url) throws IOException {
        List<JsonObject> records = new ArrayList<>();
        int totalPages = 1;
        for (int page = 1; page <= totalPages; page++) {
            JsonObject body = JsonParser.parseString(fetcher.get(url + "&page=" + page)).getAsJsonObject();
            totalPages = body.get("total_pages").getAsInt();
            for (JsonElement record : body.getAsJsonArray("data")) {
                records.add(record.getAsJsonObject());
            }
        }
        return records;
    }

    /** The field's text, or null when it is missing, null or empty. */
    static String text(JsonObject object, String field) {
        JsonElement value = object.get(field);
        if (value == null || value.isJsonNull()) {
            return null;
        }
        String s = value.getAsString();
        return s.trim().isEmpty() ? null : s;
    }

    static String httpGet(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        try (Scanner scanner = new Scanner(connection.getInputStream(), "UTF-8")) {
            return scanner.useDelimiter("\\A").next(); // read the whole body
        }
    }

    public static void main(String[] args) throws IOException {
        for (String line : getAuthorHistory(args[0])) {
            System.out.println(line);
        }
    }
}