package AquaMonitor;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private static final int PORT = 5000;
    private static final ExecutorService pool =
            Executors.newCachedThreadPool();

    public static void main(String[] args) {

        System.out.println("\n");
        System.out.println("====================================================");
        System.out.println("       AQUAMONITOR - WATER TANK SERVER");
        System.out.println("====================================================");
        System.out.println("  Protocol : TCP");
        System.out.println("  Port     : " + PORT);
        System.out.println("  Status   : STARTING");
        System.out.println("====================================================");

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("\n[SUCCESS] Server started successfully.");
            System.out.println("[WAITING] Waiting for tank clients...\n");

            while (true) {
                Socket socket = server.accept();
                pool.execute(() -> handleClient(socket));
            }

        } catch (Exception e) {
            System.out.println("[SERVER ERROR] " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    private static void handleClient(Socket socket) {

        String tankId = "Unknown";

        try (
            Socket client = socket;
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            PrintWriter output = new PrintWriter(
                    client.getOutputStream(), true)
        ) {

            System.out.println("[CONNECTED] "
                    + client.getInetAddress().getHostAddress());

            String message;

            while ((message = input.readLine()) != null) {

                String[] parts = message.split("\\|");

                if (parts.length != 2) {
                    output.println("ERROR|Invalid message");
                    continue;
                }

                tankId = parts[0].trim();

                int level;

                try {
                    level = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException e) {
                    output.println("ERROR|Invalid water level");
                    continue;
                }

                if (tankId.isEmpty() || level < 0 || level > 100) {
                    output.println("ERROR|Invalid tank data");
                    continue;
                }

                String status;

                if (level < 25) {
                    status = "LOW";
                } else if (level > 85) {
                    status = "HIGH";
                } else {
                    status = "NORMAL";
                }

                String time = LocalTime.now().format(
                        DateTimeFormatter.ofPattern("HH:mm:ss"));

                System.out.println("\n----------------------------------------------------");
                System.out.println("  TIME       : " + time);
                System.out.println("  TANK ID    : " + tankId);
                System.out.println("  WATER LEVEL: " + level + "%");
                System.out.println("  STATUS     : " + status);
                System.out.println("----------------------------------------------------");

                if (status.equals("LOW")) {
                    System.out.println("  [ALERT] Water level is LOW!");
                } else if (status.equals("HIGH")) {
                    System.out.println("  [ALERT] Tank is almost FULL!");
                } else {
                    System.out.println("  [OK] Water level is NORMAL.");
                }

                output.println("STATUS|" + status + "|" + level);
            }

        } catch (Exception e) {
            System.out.println("[CONNECTION ERROR] " + tankId
                    + ": " + e.getMessage());
        }

        System.out.println("[DISCONNECTED] " + tankId);
    }
}
