package tools.report;

import java.net.http.HttpClient;
import java.util.List;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("report");
        HttpClient client = HttpClient.newHttpClient();
        System.out.println(List.of(logger.getName(), client.version()));
    }
}
