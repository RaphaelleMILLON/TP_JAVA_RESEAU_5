import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class ConnectionThread extends Thread {
    private Socket clientSocket;
    private int clientId;

    public ConnectionThread(Socket clientSocket, int clientId) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        setName("ClientHandler-" + clientId);
    }

    @Override
    public void run() {
        System.out.println("[" + LocalDateTime.now() + "] Client #" + clientId + " connected from " + clientSocket.getInetAddress());
        MultithreadedTCPServer.activeClients.incrementAndGet();
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);
            out.println("Welcome! You are client #" + clientId);
            String line;
            while ((line = in.readLine()) != null && !line.equals("quit")) {
                MultithreadedTCPServer.totalMessages.incrementAndGet();
                System.out.println("Received from client #" + clientId + ": " + line);
                out.println(clientSocket.getInetAddress() + " : " + line);
            }
        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            System.err.println("Client " + clientId + " error: " + e.getMessage());
        }
        MultithreadedTCPServer.activeClients.decrementAndGet();
        System.out.println("[" + LocalDateTime.now() + "] Client #" + clientId + " disconnected"
                + " | activeClients = " + MultithreadedTCPServer.activeClients.get()
                + " | totalMessages = " + MultithreadedTCPServer.totalMessages.get());
        MultithreadedTCPServer.printThreadStats();
    }
}