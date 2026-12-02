package upark.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

/**
 * WebServer
 * Starts the small web server that comes with Java (no Tomcat or Spring needed).
 *   /api/...  -> ApiHandler          (the Java program talking to the website)
 *   everything else -> StaticFileHandler (the HTML, CSS and JS files in "web")
 */
public class WebServer {
    private final HttpServer server;

    public WebServer(int port, Path webFolder, ApiHandler api) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", api);
        server.createContext("/", new StaticFileHandler(webFolder));
        server.setExecutor(Executors.newFixedThreadPool(8));
    }

    public void start() {
        server.start();
    }
}
