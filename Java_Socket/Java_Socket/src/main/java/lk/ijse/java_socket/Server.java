package lk.ijse.java_socket;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Vector;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;


public class Server {


    @FXML private TextArea a_message;
    @FXML private TextField s_message;

    private final CopyOnWriteArrayList<DataOutputStream> clientOutputs = new CopyOnWriteArrayList<>();
    private final AtomicInteger clientCounter = new AtomicInteger(0);
    private static final int MAX_CLIENTS = 5;

    public void initialize() {
        Thread serverThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(6000)) {
                Platform.runLater(() -> a_message.appendText("Server started on port 6000...\n"));

                while (true) {
                    Socket clientSocket = serverSocket.accept();

                    if (clientCounter.get() >= MAX_CLIENTS) {

                        new DataOutputStream(clientSocket.getOutputStream())
                                .writeUTF("__REJECTED__");
                        clientSocket.close();
                        continue;
                    }

                    int clientId = clientCounter.incrementAndGet();
                    String clientName = "Client " + clientId;

                    Platform.runLater(() ->
                            a_message.appendText(clientName + " connected: "
                                    + clientSocket.getRemoteSocketAddress() + "\n"));

                    DataOutputStream dos = new DataOutputStream(clientSocket.getOutputStream());
                    clientOutputs.add(dos);


                    dos.writeUTF("__NAME__" + clientName);
                    dos.flush();


                    broadcast(". " + clientName + " joined the chat.", null);


                    Thread clientThread = new Thread(() -> {
                        try (DataInputStream dis = new DataInputStream(clientSocket.getInputStream())) {
                            while (!clientSocket.isClosed()) {
                                String message = dis.readUTF();
                                if (message.equals("exit")) {
                                    broadcast(". " + clientName + " left the chat.", dos);
                                    Platform.runLater(() ->
                                            a_message.appendText(clientName + " disconnected.\n"));
                                    break;
                                }
                                String formatted = clientName + ": " + message;
                                Platform.runLater(() -> a_message.appendText(formatted + "\n"));
                                broadcast(formatted, dos);
                            }
                        } catch (IOException e) {
                            broadcast(". " + clientName + " lost connection.", dos);
                            Platform.runLater(() ->
                                    a_message.appendText(clientName + " lost connection.\n"));
                        } finally {
                            clientOutputs.remove(dos);
                            clientCounter.decrementAndGet();
                            try { clientSocket.close(); } catch (IOException ignored) {}
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                }

            } catch (IOException e) {
                Platform.runLater(() -> a_message.appendText("Server error: " + e.getMessage() + "\n"));
            }
        });

        serverThread.setDaemon(true);
        serverThread.start();
    }


    private void broadcast(String message, DataOutputStream exclude) {
        for (DataOutputStream dos : clientOutputs) {
            if (dos == exclude) continue;
            try {
                dos.writeUTF(message);
                dos.flush();
            } catch (IOException ignored) {}
        }
    }

    @FXML
    void send_message(ActionEvent event) {
        String message = s_message.getText().trim();
        if (message.isEmpty()) return;

        String formatted = "Server: " + message;
        a_message.appendText(formatted + "\n");
        s_message.clear();
        broadcast(formatted, null);
    }
}