import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class MultithreadedTCPServer {
    private int port;
    private int nextClientId = 0;
    public static AtomicInteger activeClients = new AtomicInteger(0);
    public static AtomicInteger totalMessages = new AtomicInteger(0);

    public MultithreadedTCPServer(int port) {
        this.port = port;
    }

    public MultithreadedTCPServer() {
        this(8080);
    }

    public void launch() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Multithreaded server started on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                new ConnectionThread(clientSocket, clientId).start();
                System.out.println("Active threads: " + Thread.activeCount());
                printThreadStats();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public static void printThreadStats() {
        Runtime runtime = Runtime.getRuntime();
        System.out.println("=== Thread statistics ===");
        System.out.println("Active threads: " + Thread.activeCount());
        System.out.println("Memory used: "
            + (runtime.totalMemory() - runtime.freeMemory()) / 1024 + " KB");
    }

    @Override
    public String toString() {
        return "MultithreadedTCPServer{" + "port=" + port + '}';
    }

    public static void main(String[] args) {
        MultithreadedTCPServer server;

        if (args.length > 0) {
            int port = Integer.parseInt(args[0]);
            server = new MultithreadedTCPServer(port);
        } else {
            server = new MultithreadedTCPServer();
        }

        System.out.println(server);
        server.launch();
    }
}