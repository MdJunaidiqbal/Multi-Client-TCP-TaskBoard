import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class TaskBoardClient {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  Hello! Welcome to TaskBoard CLI");
        System.out.println("  Connecting to " + HOST + ":" + PORT + "...");
        System.out.println("=========================================");

        try (
            Socket socket = new Socket(HOST, PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            String greeting = in.readLine();
            if (greeting != null) {
                System.out.println(greeting);
            }

            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String userInput = scanner.nextLine().trim();
                if (userInput.isEmpty()) {
                    continue;
                }

                out.println(userInput);

                String response = in.readLine();
                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }

                System.out.println(response);

                if (response.startsWith("COUNT ")) {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                        if ("END".equals(line)) {
                            break;
                        }
                    }
                }

                if (userInput.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        }
    }
}