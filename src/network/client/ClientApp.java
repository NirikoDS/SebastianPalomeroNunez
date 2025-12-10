
package network.client;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javafx.application.Platform;
import ui.SceneFactory;
import ui.scenes.RoomScene;

public class ClientApp {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    
    private Thread listenerThread;

    
    private boolean connected = false;
    private boolean reconnecting = false;
    
    private volatile boolean waiting = false;
    private List<String> responseLines = new ArrayList<>();

    private SceneFactory sceneFactory;
    
    private String name = "";
    private String room = "";
    
    
    public ClientApp(SceneFactory sceneFactory) {
        this.sceneFactory = sceneFactory;
    		connect();
        if (connected) startListener();
    }
    
    public ClientApp() {
        connect();
        if (connected) startListener();
    }

    private void connect() {
        try {
            this.socket = new Socket("localhost", 5000);
            this.out = new PrintWriter(socket.getOutputStream(), true);
            this.in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            connected = true;

        } catch (IOException e) {
            System.out.println("Unable to connect: " + e.getMessage());
            connected = false;
        }
    }

    public boolean isConnected() {
        return connected;
    }

    //  #################################################  LISTENER THREAD  ################################################# 

    private void startListener() {
        listenerThread = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {

                    if (waiting) {
                        if (line.trim().equals("END")) {
                            waiting = false;    // <── correct!
                            continue;
                        }
                        responseLines.add(line);
                        continue;
                    }
                    else {
	                    	if (line.trim().equals("UPDATE_PLAYERS")) {
	                    	    System.out.println("UPDATE_PLAYERS received — fetching player list...");
	                    	    fetchAndUpdatePlayersAsync();
	                    	}

                    		
                    }

                    // NORMAL BROADCAST MESSAGE
                    if (!line.trim().equals("END"))
                        System.out.println("[SERVER] " + line);
                }

            } catch (IOException e) {
                connected = false;
                System.out.println("Disconnected from server.");
            }
        });

        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    
    private void stopListener() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        try { if (listenerThread != null) listenerThread.interrupt(); } catch (Exception ignored) {}
    }
    
    
    private void fetchAndUpdatePlayersAsync() {
        // run in a new thread so we don't block the listener
        new Thread(() -> {
            // protect against no room set
            if (this.room == null || this.room.isEmpty()) return;

            //List<String> players = getPlayerInRoom(); 
            getPlayerInRoom();						// this calls waitForResponse() and is safe here
            
            // Now update UI on JavaFX thread
            if (this.sceneFactory != null) {
                Platform.runLater(() -> {
                    if (this.sceneFactory.getCurrent() instanceof RoomScene) {

                    		((RoomScene) this.sceneFactory.getCurrent()).refreshPlayersAsync();

                    }
                });
            }
        }, "fetchPlayersThread").start();
    }



    //  #################################################  WAIT FOR RESPONSE  ################################################# 
    private List<String> waitForResponse(String msg) {
        responseLines.clear();
        waiting = true;

        if (!connected) {
            if (!reconnect()) {
                waiting = false;
                return null;
            }
        }
        
        System.out.println(msg);
        this.out.println(msg);
        
        // wait until the listener receives ALL lines AND sees END
        while (waiting && connected) {
            try { Thread.sleep(5); } catch (InterruptedException e) {}
        }

        return new ArrayList<>(responseLines);
    }

    
    private boolean reconnect() {
        if (reconnecting) return false;
        reconnecting = true;

        System.out.println("[CLIENT] Connection lost. Attempting to reconnect...");

        int attempts = 0;

        while (attempts < 5 && !connected) {
            attempts++;

            try {
                System.out.println("[CLIENT] Reconnect attempt " + attempts + "/5...");

                stopListener(); // ❗ STOP OLD LISTENER FIRST

                socket = new Socket("localhost", 5000);
                out = new PrintWriter(socket.getOutputStream(), true);
                in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                out.println("SET_NAME " + name);
                connected = true;

                System.out.println("[CLIENT] Reconnected successfully!");
                
                // RESET ALL WAIT STATES
                waiting = false;
                responseLines.clear();
                
                startListener(); // CLEAN NEW LISTENER

                reconnecting = false;
                return true;

            } catch (IOException e) {
                System.out.println("[CLIENT] Reconnect failed: " + e.getMessage());
            }

            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        }

        System.out.println("[CLIENT] Could not reconnect after 5 attempts.");
        reconnecting = false;
        return false;
    }

    
    // ################################################# COMAND FUNCTIONS #################################################
    public boolean setName(String name) {
        if (waiting) return false;
        if (reconnecting) return false;
        List<String> lines = waitForResponse("SET_NAME " + name);

        if (lines == null || lines.isEmpty()) return false;
        
        System.out.println("[CLIENT] Server: " + lines.get(0));

        if (lines.get(0).startsWith("REGISTERED")) {
            this.name = name;
            return true;
        }
        return false;
    }
    
    public String hostRoom() {
        if (waiting) return "";
        if (reconnecting) return "";
        List<String> lines = waitForResponse("HOST_ROOM");

        if (lines == null || lines.isEmpty()) return "";
        
        System.out.println("[CLIENT] Server: " + lines.get(0));

        if (lines.get(0).startsWith("ROOM_CREATED")) {
            this.room = lines.get(0).split(" ", 2)[1];
            return lines.get(0);
        }
        return "";
    }
    
    public boolean joinRoom(String roomId) {
        if (waiting) return false;
        if (reconnecting) return false;
        List<String> lines = waitForResponse("JOIN_ROOM " + roomId);

        if (lines == null || lines.isEmpty()) return false;

        if (lines.get(0).startsWith("JOINED")) {
        		this.room = roomId;
            System.out.println("[CLIENT] Joined room " + roomId);
            return true;
        } else {
        		System.out.println("[CLIENT] Server: " + lines.getFirst());
            return false;
        }
    }

    public boolean leaveRoom() {
        if (waiting) return false;
        if (reconnecting) return false;
        List<String> lines = waitForResponse("LEAVE_ROOM");

        if (lines == null || lines.isEmpty()) return false;

        if (lines.get(0).startsWith("LEFT_ROOM")) {	
        		System.out.println("[CLIENT] Left room");
        		this.room = "";
        		return true;
        } else {
        		System.out.println("[CLIENT] Server: " + lines.get(0));
            return false;
        }
    }
    
    public List<String> getRooms() {
    		List<String> rooms = new ArrayList<>();
    		
    		if (waiting) return rooms;
        if (reconnecting) return rooms;
        List<String> lines = waitForResponse("LIST_ROOMS");
        

        if (lines == null || lines.isEmpty()) return rooms;
        
        for (String line : lines) {
	        	if (line.startsWith("ROOM")) {	
	        		System.out.println("[CLIENT] " + line);
	        		rooms.add(line);
	        } else {
	        		System.out.println("[CLIENT] Server: " + line);
	        }
        }
        
        return rooms;
    }
    
    public List<String> getPlayerInRoom() {
		List<String> players = new ArrayList<>();
		
		if (waiting) return players;
	    if (reconnecting) return players;
	    List<String> lines = waitForResponse("LIST_PLAYERS " + this.room);
	    
	
	    if (lines == null || lines.isEmpty()) return players;
	    
	    for (String line : lines) {
	        	if (line.startsWith("PLAYER")) {	
	        		System.out.println("[CLIENT] " + line);
	        		players.add(line);
	        } else {
	        		System.out.println("[CLIENT] Server: " + line);
	        }
	    }
	    
	    return players;
	}
    
    
    // #################################################  MAIN  ################################################# 
    
    @SuppressWarnings("resource")
    public static void main(String[] args) {
        ClientApp client = new ClientApp();
        if (!client.isConnected()) {
            System.out.println("Cannot connect to server. Exiting.");
            return;
        }

        Scanner sc = new Scanner(System.in);

        System.out.println("Commands:");
        System.out.println("1) host");
        System.out.println("2) join <roomId>");
        System.out.println("3) players");
        System.out.println("4) rooms");
        System.out.println("5) leave");

        while (true) {
            String cmd = sc.nextLine();

            if (cmd.equals("host")) {
                client.hostRoom();
            } else if (cmd.startsWith("join")) {
                String[] parts = cmd.split(" ", 2);
                if (parts.length < 2 || parts[1].trim().isEmpty()) {
                    System.out.println("EMPTY COMMAND: you must specify a room ID");
                } else {
                    client.joinRoom(parts[1]);
                }
            } else if (cmd.startsWith("msg")) {
                if (cmd.length() <= 4 || cmd.substring(4).trim().isEmpty()) {
                    System.out.println("EMPTY COMMAND: message cannot be empty");
                } else {
                    client.out.println("SEND " + cmd.substring(4).trim());
                }
            } else if (cmd.startsWith("players")) {
            		client.getPlayerInRoom();
            } else if (cmd.equals("leave")) {
                client.leaveRoom();
            } else if (cmd.equals("rooms")) {
                client.getRooms();
            } else {
                System.out.println("Unknown command");
            }
        }
    }
}