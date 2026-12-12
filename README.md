# Multi-Client TCP Task Board

A command-line (CLI) shared task board in Java built with TCP sockets (`ServerSocket` and `Socket`) on port `8080`. Multiple clients can connect to the same server to manage tasks together.

## Key Features

- Multi-client TCP server using an `ExecutorService` thread pool and `synchronized` access to the shared task list
- Commands: `ADD`, `LIST`, `DONE`, `DEL`, `CLEAR`, `HELP`, and `QUIT`
- Shows which client port added each task (`by :<clientPort>`)
- Welcome banner and framed multi-line outputs (`COUNT ... END`) for `LIST` and `HELP`

## How Sockets Are Used

- **`ServerSocket`:** Runs on the server (`port 8080`) and accepts incoming client connections via `accept()`.
- **`Socket`:** Connects the client to `127.0.0.1:8080` and provides the input/output streams (`BufferedReader` and `PrintWriter`) for sending commands and reading replies.

## How to Compile and Run

Open PowerShell in your project folder and compile both files:

```powershell
cd "C:\Users\Mohammed Junaid\cn-sticky-board"
javac TaskBoardServer.java TaskBoardClient.java
