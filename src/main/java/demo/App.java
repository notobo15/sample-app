package demo;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class App {
    public static void main(String[] args) throws Exception {
        String version = System.getenv().getOrDefault("APP_VERSION", "dev");
        byte[] body = renderPage(version).getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        System.out.println("Listening on 8080, version " + version);
    }

    static String renderPage(String version) throws IOException {
        try (var in = App.class.getResourceAsStream("/index.html")) {
            if (in == null) {
                throw new IOException("Missing resource: /index.html");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("{{java}}", escapeHtml(System.getProperty("java.version")))
                    .replace("{{version}}", escapeHtml(version));
        }
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
