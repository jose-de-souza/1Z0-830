package dev.education.springmini;

public record HttpResponse(int status, String contentType, String body) {
    public static HttpResponse json(int status, String body) {
        return new HttpResponse(status, "application/json; charset=utf-8", body);
    }

    public static HttpResponse noContent() {
        return new HttpResponse(204, "text/plain; charset=utf-8", "");
    }
}