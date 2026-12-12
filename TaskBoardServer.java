import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskBoardServer {
    private static final int PORT = 8080;

    private static class Task {
        final int id;
        final String text;
        final int createdByPort;
        boolean done;

        Task(int id, String text, int createdByPort) {
            this.id = id;
            this.text = text;
            this.createdByPort = createdByPort;
            this.done = false;
        }

        String format() {
            String status = done ? "[DONE]" : "[OPEN]";
            return id + ". " + status + " " + text + " (by :" + createdByPort + ")";
        }
    }

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public void start() {
        System.out.println("[SERVER] TaskBoard TCP Server starting on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                String remote = clientSocket.getRemoteSocketAddress().toString();
                System.out.println("[SERVER] Client connected: " + remote);
                pool.execute(() -> handleClient(clientSocket));
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    private void handleClient(Socket socket) {
        int clientPort = socket.getPort();
        String remote = socket.getRemoteSocketAddress().toString();

        try (
            socket;
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out.println("CONNECTED to TaskBoardServer (port " + PORT + "). Type HELP for commands.");

            String line;
            while ((line = in.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                System.out.println("[SERVER] " + remote + " -> " + trimmed);

                String upper = trimmed.toUpperCase();
                if ("QUIT".equals(upper)) {
                    out.println("BYE");
                    break;
                } else if ("HELP".equals(upper)) {
                    out.println("COUNT 6");
                    out.println("ADD <text>  - Add a new task");
                    out.println("LIST        - Show all tasks on the shared board");
                    out.println("DONE <id>   - Mark a task as completed");
                    out.println("DEL <id>    - Delete a task by ID");
                    out.println("CLEAR       - Remove all tasks");
                    out.println("QUIT        - Disconnect from server");
                    out.println("END");
                } else if ("LIST".equals(upper)) {
                    synchronized (tasks) {
                        out.println("COUNT " + tasks.size());
                        for (Task t : tasks) {
                            out.println(t.format());
                        }
                        out.println("END");
                    }
                } else if ("CLEAR".equals(upper)) {
                    synchronized (tasks) {
                        tasks.clear();
                    }
                    out.println("OK: Cleared all tasks");
                } else if (upper.startsWith("ADD ")) {
                    String text = trimmed.substring(4).trim();
                    if (text.isEmpty()) {
                        out.println("ERR: Task text cannot be empty");
                    } else {
                        int id = idGenerator.getAndIncrement();
                        Task task = new Task(id, text, clientPort);
                        synchronized (tasks) {
                            tasks.add(task);
                        }
                        out.println("OK: Added #" + id + " \"" + text + "\"");
                    }
                } else if (upper.startsWith("DONE ")) {
                    Integer id = parseId(trimmed.substring(5).trim());
                    if (id == null) {
                        out.println("ERR: Usage: DONE <numeric_id>");
                    } else {
                        boolean found = false;
                        synchronized (tasks) {
                            for (Task t : tasks) {
                                if (t.id == id) {
                                    t.done = true;
                                    found = true;
                                    break;
                                }
                            }
                        }
                        out.println(found ? "OK: Marked #" + id + " as DONE" : "ERR: Task #" + id + " not found");
                    }
                } else if (upper.startsWith("DEL ")) {
                    Integer id = parseId(trimmed.substring(4).trim());
                    if (id == null) {
                        out.println("ERR: Usage: DEL <numeric_id>");
                    } else {
                        boolean removed = false;
                        synchronized (tasks) {
                            removed = tasks.removeIf(t -> t.id == id);
                        }
                        out.println(removed ? "OK: Deleted #" + id : "ERR: Task #" + id + " not found");
                    }
                } else {
                    out.println("ERR: Unknown command. Type HELP to see available commands.");
                }
            }
        } catch (IOException e) {
            System.out.println("[SERVER] Connection ended with " + remote + ": " + e.getMessage());
        } finally {
            System.out.println("[SERVER] Client disconnected: " + remote);
        }
    }

    private Integer parseId(String raw) {
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void main(String[] args) {
        new TaskBoardServer().start();
    }
}