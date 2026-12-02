import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class LoadTestClient {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;
    private static final int N = 200;    
    private static final int M = 1000;   

    public static void main(String[] args) throws InterruptedException {
        long start = System.currentTimeMillis();
        Thread[] clients = new Thread[N];

        for (int i = 0; i < N; i++) {
            clients[i] = new Thread(() -> {
                try (Socket socket = new Socket(HOST, PORT)) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                    in.readLine();   

                    for (int j = 0; j < M; j++) {
                        out.println("message " + j);
                        in.readLine();   
                    }
                } catch (IOException e) {
                    System.err.println("Client error: " + e.getMessage());
                }
            });
            clients[i].start();
            Thread.sleep(10);   
        }

        for (Thread t : clients) {
            t.join();
        }
        long duration = System.currentTimeMillis() - start;
        System.out.println("All clients finished. Expected totalMessages = " + (N * M));
        System.out.println("Total duration: " + duration + " ms");
    }
}