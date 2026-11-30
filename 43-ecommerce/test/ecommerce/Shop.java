package ecommerce;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What the tests need to talk to a running application over HTTP and to state what they found. */
final class Shop {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseUrl;

    Shop(int port) {
        baseUrl = "http://localhost:" + port;
    }

    HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).GET());
    }

    HttpResponse<String> delete(String path) throws IOException, InterruptedException {
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path)).DELETE());
    }

    /** Sends a form; the values are given as name, value, name, value and so on. */
    HttpResponse<String> post(String path, String... form) throws IOException, InterruptedException {
        return sendForm("POST", path, form);
    }

    HttpResponse<String> put(String path, String... form) throws IOException, InterruptedException {
        return sendForm("PUT", path, form);
    }

    HttpResponse<String> patch(String path, String... form) throws IOException, InterruptedException {
        return sendForm("PATCH", path, form);
    }

    private HttpResponse<String> sendForm(String method, String path, String... form)
            throws IOException, InterruptedException {
        StringBuilder body = new StringBuilder();
        for (int index = 0; index < form.length; index += 2) {
            if (!body.isEmpty()) {
                body.append('&');
            }
            body.append(URLEncoder.encode(form[index], StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(form[index + 1], StandardCharsets.UTF_8));
        }
        return send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(body.toString())));
    }

    private HttpResponse<String> send(HttpRequest.Builder request) throws IOException, InterruptedException {
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** The first value of a property in a JSON text, as it is written there: 17, true or "PAID". */
    static String value(String json, String property) {
        Matcher matcher = Pattern.compile("\"" + property + "\":(\"[^\"]*\"|[^,}\\]]+)").matcher(json);
        if (!matcher.find()) {
            throw new AssertionError("No property " + property + " in " + json);
        }
        return matcher.group(1);
    }

    /** How often a property occurs in a JSON text; counts the orders in a list by their "total". */
    static int count(String json, String property) {
        Matcher matcher = Pattern.compile("\"" + property + "\":").matcher(json);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    static void require(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }

    static void ok(String description) {
        System.out.println("ok  " + description);
    }
}
