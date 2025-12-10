package app;

import audio.Mixer;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import network.client.ClientApp;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class AppModel {

    private String serverName;
    private ClientApp client;
    private String username;
    public Mixer mixer = new Mixer(this);

    private Image backCard;
    private int backIndex = 0; // --------------------
    private Image[] backCardParts = new Image[5]; // 5 pieces
    
    private boolean listener = false;
    private String theme = "Classic"; // --------------------
    
    
    private int custom[];
    private int customSuit;
    private int customBust;
    
    private int soundVolume, musicVolume, generalVolume; // ----------------------------
    
    public AppModel() {
        super();
        
        loadConfig();
        
        try {
        		mixer.setGeneralVolume(generalVolume);
        		mixer.setMusicVolume(musicVolume);
        		mixer.setSoundVolume(soundVolume);
            mixer.playMusic("CasinoJazz");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Load your big image
        backCard = new Image("scenes/backcards.png");

        // Split the image immediately
        splitBackCard();
    }

    private void splitBackCard() {
        int width = (int) backCard.getWidth();
        int height = (int) backCard.getHeight();

        int topHeight = height / 2;
        int bottomHeight = height / 2;

        int topWidth = width / 3;      // 3 top slices
        
        // --- TOP ROW (3) ---
        backCardParts[0] = new WritableImage(backCard.getPixelReader(), 0, 0, topWidth, topHeight);
        backCardParts[1] = new WritableImage(backCard.getPixelReader(), topWidth, 0, topWidth, topHeight);
        backCardParts[2] = new WritableImage(backCard.getPixelReader(), topWidth * 2, 0, topWidth, topHeight);

        // --- BOTTOM ROW (2 LEFT) ---
        backCardParts[3] = new WritableImage(backCard.getPixelReader(), 0, topHeight, topWidth, bottomHeight);
        backCardParts[4] = new WritableImage(backCard.getPixelReader(), topWidth, topHeight, topWidth, bottomHeight);

        // (ignore the rightmost region completely)

    }
    


    public void saveConfig() {
        try {
            Properties props = new Properties();

            props.setProperty("theme", theme);
            props.setProperty("backIndex", String.valueOf(backIndex));

            props.setProperty("generalVolume", String.valueOf(generalVolume));
            props.setProperty("musicVolume", String.valueOf(musicVolume));
            props.setProperty("soundVolume", String.valueOf(soundVolume));

            props.store(new FileOutputStream("config.properties"), "App Settings Saved");

            System.out.println("Config saved.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadConfig() {
        try {
            Properties props = new Properties();
            FileInputStream in = new FileInputStream("config.properties");
            props.load(in);
            in.close();

            // Load values
            theme = props.getProperty("theme", "Classic"); // default
            backIndex = Integer.parseInt(props.getProperty("backIndex", "0"));

            generalVolume = Integer.parseInt(props.getProperty("generalVolume", "10"));
            musicVolume   = Integer.parseInt(props.getProperty("musicVolume", "10"));
            soundVolume   = Integer.parseInt(props.getProperty("soundVolume", "10"));

            System.out.println("Config loaded.");
        } catch (Exception e) {
            System.out.println("No config found — using defaults.");
        }
    }

    
    // Getters
    public Image getBackCardPart(int index) {
        return backCardParts[index];
    }
    
    public Image getBackCardPart() {
        return backCardParts[backIndex];
    }
    
    	public void setBackIndex(int i) {
    		this.backIndex = i;
    	}
    	
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public ClientApp getClient() {
		return client;
	}

	public void setClient(ClientApp client) {
		this.client = client;
	}

	public String getServerName() {
		return serverName;
	}

	public void setServerName(String serverName) {
		this.serverName = serverName;
	}

	public String getTheme() {
		return theme;
	}

	public void setTheme(String theme) {
		this.theme = theme;
	}
	
	public boolean getListener() {

		return listener;
	}

	public void setListener(boolean b) {
		this.listener = b;
	}

	public int getGeneralVolume() {
		return generalVolume;
	}

	public void setGeneralVolume(int generalVolume) {
		this.generalVolume = generalVolume;
	}

	public int getMusicVolume() {
		return musicVolume;
	}

	public void setMusicVolume(int musicVolume) {
		this.musicVolume = musicVolume;
	}

	public int getSoundVolume() {
		return soundVolume;
	}

	public void setSoundVolume(int soundVolume) {
		this.soundVolume = soundVolume;
	}

	public int[] getCustom() {
		return custom;
	}

	public void setCustom(int custom[]) {
		this.custom = custom;
	}

	public int getCustomBust() {
		return customBust;
	}

	public void setCustomBust(int customBust) {
		this.customBust = customBust;
	}

	public int getCustomSuit() {
		return customSuit;
	}

	public void setCustomSuit(int customSuit) {
		this.customSuit = customSuit;
	}
}
