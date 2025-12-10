package network.server;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class RoomServer {

    private static final int PORT = 5000;

    // Thread-safe maps
    private static Map<String, CopyOnWriteArrayList<ClientHandler>> rooms = new ConcurrentHashMap<>();

    // Keep track of the next client index for each room
    private static final Map<String, Integer> nextClientIndex = new ConcurrentHashMap<>();
    
    private static final Map<String, ScheduledFuture<?>> roomTimers = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static void scheduleNextMessage(String roomId) {
        // Cancel old timer if exists
        ScheduledFuture<?> old = roomTimers.get(roomId);
        if (old != null) old.cancel(false);

        Runnable task = new Runnable() {
            @Override
            public void run() {
                CopyOnWriteArrayList<ClientHandler> clients = rooms.get(roomId);
                if (clients == null || clients.size() < 2) {
                    // Not enough players, skip sending
                } else {
                    int index = nextClientIndex.getOrDefault(roomId, 0);
                    if (index >= clients.size()) index = 0;

                    ClientHandler c = clients.get(index);
                    try {
                        c.out.println("MSG You are " + (index + 1));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    nextClientIndex.put(roomId, (index + 1) % clients.size());
                }

                // 🔥 Reschedule the next message in 10 seconds
                ScheduledFuture<?> future = scheduler.schedule(this, 5, TimeUnit.SECONDS);
                roomTimers.put(roomId, future);
            }
        };

        // Start the first 10-second timer for this room
        ScheduledFuture<?> future = scheduler.schedule(task, 5, TimeUnit.SECONDS);
        roomTimers.put(roomId, future);
    }


    
    // ================== Client Handler ==================
    static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private String currentRoom = null;
        private String name = "random";

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                String msg;
                try {
                    while ((msg = in.readLine()) != null) {
                        handleCommand(msg);
                    }
                } catch (IOException e) {
                    System.out.println("Client disconnected: " + socket.getRemoteSocketAddress());
                }

                leaveRoomCleanup();

                in.close();
                out.close();
                socket.close();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void leaveRoomCleanup() {
            if (currentRoom != null) {
                CopyOnWriteArrayList<ClientHandler> list = rooms.get(currentRoom);
                if (list != null) {
                    list.remove(this);
                    broadcastUpdatePlayers(currentRoom);
                    if (list.isEmpty()) {
                        rooms.remove(currentRoom);
                        nextClientIndex.remove(currentRoom);

                        // Cancel room timer
                        ScheduledFuture<?> f = roomTimers.remove(currentRoom);
                        if (f != null) f.cancel(false);
                    }
                }
                currentRoom = null;
            }
        }


        private void broadcastUpdatePlayers(String roomId) {
            List<ClientHandler> clients = rooms.get(roomId);
            if (clients == null) return;
            for (ClientHandler c : clients) {
                c.out.println("UPDATE_PLAYERS");
            }
        }

        private void handleCommand(String msg) {
            String[] parts = msg.split(" ");

            switch (parts[0]) {
	            case "HOST_ROOM":
	                if (currentRoom != null) {
	                    out.println("ERROR Already in a room (" + currentRoom + ")");
	                    out.println("END");
	                    break;
	                }
	
	                String roomId = UUID.randomUUID().toString().substring(0, 6);
	                rooms.put(roomId, new CopyOnWriteArrayList<>());
	                rooms.get(roomId).add(this);
	
	                currentRoom = roomId;
	
	                // Initialize rotation index
	                nextClientIndex.put(roomId, 0);
	
	                // Schedule first message for this room
	                scheduleNextMessage(roomId);
	
	                out.println("ROOM_CREATED " + roomId);
	                out.println("END");
	                break;


	            case "JOIN_ROOM":
	                if (currentRoom != null) {
	                    out.println("ERROR Already in a room (" + currentRoom + ")");
	                    out.println("END");
	                    break;
	                }

	                if (parts.length < 2) {
	                    out.println("ERROR Missing room ID");
	                    out.println("END");
	                    break;
	                }

	                String joinId = parts[1];
	                CopyOnWriteArrayList<ClientHandler> list = rooms.get(joinId);

	                if (list == null) {
	                    out.println("ERROR Room does not exist");
	                    out.println("END");
	                } else {
	                    list.add(this);
	                    currentRoom = joinId;
	                    out.println("JOINED " + joinId);
	                    out.println("END");
	                    broadcastUpdatePlayers(joinId);

	                    // Reset the timer so next 10s starts fresh
	                    scheduleNextMessage(joinId);
	                }
	                break;


                case "LIST_PLAYERS":
                    if (parts.length < 2) { out.println("ERROR Missing room ID"); out.println("END"); break; }
                    CopyOnWriteArrayList<ClientHandler> clientsInRoom = rooms.get(parts[1]);
                    if (clientsInRoom == null) { out.println("ERROR Room does not exist"); out.println("END"); break; }
                    for (ClientHandler c : clientsInRoom) out.println("PLAYER " + c.name);
                    out.println("END");
                    break;

                case "SEND":
                    if (currentRoom == null) { out.println("ERROR Not in a room"); out.println("END"); break; }
                    String message = msg.substring(5);
                    for (ClientHandler c : rooms.get(currentRoom)) c.out.println("MSG " + message);

                    // Reset timer for room so 10s countdown starts over
                    scheduleNextMessage(currentRoom);
                    break;


                case "SET_NAME":
                    if (parts.length < 2) break;
                    this.name = parts[1];
                    System.out.println("Client connected with name: " + name + " (" + socket.getRemoteSocketAddress() + ")");
                    out.println("REGISTERED");
                    out.println("END");
                    break;

                case "LEAVE_ROOM":
                    if (currentRoom == null) { out.println("ERROR Not in a room"); out.println("END"); break; }
                    leaveRoomCleanup();
                    out.println("LEFT_ROOM");
                    out.println("END");
                    break;

                case "LIST_ROOMS":
                    if (rooms.isEmpty()) { out.println("ROOM_LIST_EMPTY"); out.println("END"); break; }
                    for (Map.Entry<String, CopyOnWriteArrayList<ClientHandler>> entry : rooms.entrySet()) {
                        out.println("ROOM " + entry.getKey() + " PLAYERS " + entry.getValue().size());
                    }
                    out.println("END");
                    break;

                default:
                    out.println("ERROR Unknown command");
                    out.println("END");
            }
        }
    }
}
