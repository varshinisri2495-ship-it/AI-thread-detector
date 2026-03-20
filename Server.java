import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Server {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve index.html
        server.createContext("/", exchange -> {
            if (exchange.getRequestURI().getPath().equals("/")) {
                File file = new File("public/index.html");
                byte[] response = Files.readAllBytes(file.toPath());
                exchange.getResponseHeaders().add("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
                exchange.close();
            }
        });

        // Serve CSS and JS files
        server.createContext("/public", exchange -> {
            String path = "public" + exchange.getRequestURI().getPath().replace("/public", "");
            File file = new File(path);
            if (file.exists()) {
                String contentType = "text/plain";
                if (path.endsWith(".css")) contentType = "text/css";
                if (path.endsWith(".js")) contentType = "application/javascript";
                byte[] response = Files.readAllBytes(file.toPath());
                exchange.getResponseHeaders().add("Content-Type", contentType);
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            } else {
                exchange.sendResponseHeaders(404, -1);
            }
            exchange.close();
        });

        // Analyze API
        server.createContext("/analyze", new AnalyzeHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Server started at http://localhost:8080");
    }

    static class AnalyzeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1); // Method not allowed
                return;
            }

            InputStream input = exchange.getRequestBody();
            String content = new String(input.readAllBytes()).toLowerCase();
            int score = 0;

            if (content.contains("urgent")) score += 20;
            if (content.contains("verify")) score += 20;
            if (content.contains("click")) score += 20;
            if (content.contains("password")) score += 20;
            if (content.contains(".ru")) score += 20;

            String response = "{ \"score\": " + score + " }";

            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length());
            exchange.getResponseBody().write(response.getBytes());
            exchange.close();
        }
    }
}   

