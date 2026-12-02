import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolTCPServer {
    private int port;
    private int nextClientId = 0;
    public static AtomicInteger activeClients = new AtomicInteger(0);
    public static AtomicInteger totalMessages = new AtomicInteger(0);

    public ThreadPoolTCPServer(int port) {
        this.port = port;
    }

    public ThreadPoolTCPServer() {
        this(8080);
    }

    public void launch() {
        ExecutorService threadPool = Executors.newFixedThreadPool(10);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Thread pool server started on port " + port);

            new Thread(() -> {
                try {
                    BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
                    String line;
                    while ((line = console.readLine()) != null) {
                        if (line.equals("stop")) {
                            serverSocket.close();
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Console error: " + e.getMessage());
                }
            }).start();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                int clientId = ++nextClientId;
                threadPool.execute(new ClientHandler(clientSocket, clientId));
                printThreadStats();
            }
        } catch (IOException e) {
            System.out.println("Server stopped accepting connections");
        }

        threadPool.shutdown();
        System.out.println("Waiting for the current clients...");
        try {
            threadPool.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            System.err.println("Interrupted while waiting");
        }
        System.out.println("Server stopped");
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
        return "ThreadPoolTCPServer{" + "port=" + port + '}';
    }

    public static void main(String[] args) {
        ThreadPoolTCPServer server;

        if (args.length > 0) {
            int port = Integer.parseInt(args[0]);
            server = new ThreadPoolTCPServer(port);
        } else {
            server = new ThreadPoolTCPServer();
        }

        System.out.println(server);
        server.launch();
    }
}