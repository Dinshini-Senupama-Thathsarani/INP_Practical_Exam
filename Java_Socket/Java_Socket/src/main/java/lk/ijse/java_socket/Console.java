package lk.ijse.java_socket;

import java.io.DataOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Console {

    private static final int PORT = 6000;
    private static final int MAX_CLIENTS = 5;

    private static final CopyOnWriteArrayList<DataOutputStream> clientOutputs = new CopyOnWriteArrayList<>();
    private static final Map<String, DataOutputStream> clientMap = new ConcurrentHashMap<>();
    private static final AtomicInteger clientCounter = new AtomicInteger(0);


    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║          SERVER                  ║");
        System.out.println("╚══════════════════════════════════╝");
        System.out.println("Auction Server Started -" + PORT + "...");
        System.out.println("──────────────────────────────────────");
        System.out.println("Item: Vintage Watch | Starting Price: LKR 5000");
       // System.out.println(" ");



    }
}