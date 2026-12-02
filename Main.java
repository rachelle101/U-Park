package upark;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import upark.server.ApiHandler;
import upark.server.WebServer;
import upark.service.AuthService;
import upark.storage.DataStore;


public class Main {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        Path webFolder = Paths.get("web");
        if (!Files.isDirectory(webFolder)) {
            System.out.println("Cannot find the \"web\" folder. Run the program from the upark project folder.");
            return;
        }

        DataStore store = new DataStore(Paths.get("data", "upark-data.json"));
        store.load();

        new WebServer(port, webFolder, new ApiHandler(store, new AuthService())).start();

        System.out.println("U PARK is running!  Open  http://localhost:" + port);
        System.out.println("Admin login:  admin@upark.com  /  upark123");
        System.out.println("Press Ctrl + C to stop.");
    }
}
