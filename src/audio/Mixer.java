package audio;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import app.AppModel;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
//import javax.swing.JOptionPane;

public class Mixer {
	private int musicIndex = 0;

	// Variables for playing mixed sounds
	private Clip audio;
	private AudioInputStream audioInputStream;
	private FloatControl audioVolController;
	private double audioVolume = 10; // 0 - 10
	private float audioVolumedB = 0; //-60 - 0
	static final private String audioPaths[] = {}; // !!!!!!!!!!!!!!!!
		
	// Variables for playing the background music
	private Long currentMusicFrame;
	private Clip currentMusic = null;
	private AudioInputStream musicInputStream;
	private FloatControl musicVolController;
	private double musicVolume = 10; // 0 - 10
	private float musicVolumedB = 0; //-60 - 0
	private String musicStatus = "Stopped";
	static final private String musicPaths[] = {"src/res/music/CasinoJazz.wav", 
												"src/res/music/ChkChkBoom.wav", 
												"src/res/music/SodaPop.wav", 
												"src/res/music/ItsTiiiime.wav",
												"src/res/music/ViajandoVoy.wav"}; // !!!!!!!!!!!!!!!!
	
	// Variables for general volume
	private double generalVolume = 0; //0 - 10
	
	private float minDb = -60f;
	private float maxDb = 0f;

	private AppModel model;
	
	// CONSTRUCTOR
	public Mixer(AppModel model) {
		this.model = model;
	}
	
	private final StringProperty currentSong = new SimpleStringProperty();

	public StringProperty currentSongProperty() {
	    return currentSong;
	}

	public String getCurrentSong() {
	    return currentSong.get();
	}

	public void setCurrentSong(String song) {
	    currentSong.set(song);
	}

	
	// FIND MUSIC
	private int findMusic(String name) {
		switch (name) {
			case "CasinoJazz":
				return 0;
			case "ChkChkBoom":
				return 1;
			case "SodaPop":
				return 2;
			case "Its Tiiiiiimeeee!!":
				return 3;
			case "Viajando Voy":
				return 4;
			default:
				return -1;
		}
	}
	
	private String findMusic(int index) {
		switch (index) {
			case 0:
				return "CasinoJazz";
			case 1:
				return "ChkChkBoom";
			case 2:
				return "SodaPop";
			case 3:
				return "Its Tiiiiiimeeee!!";
			case 4:
				return "Viajando Voy";
			default:
				return "ERROR";
		}
	}
	
	
	// FIND AUDIO
	private String findSound(String name) {
		switch (name) {
		case "testSound":
			return Mixer.audioPaths[0];
		default:
			return "ERROR";
		}
	}
	
	// PLAY MUSIC
	public void playMusic(String name) 
	        throws UnsupportedAudioFileException,
	        IOException, LineUnavailableException 
	{
	    try {
	        if (this.currentMusic != null) {
	            this.stopMusic();
	        }
	        
	        musicIndex = name != null ? findMusic(name) : musicIndex;
	        File musicPath = new File(musicPaths[musicIndex]);
	        
	        // Actualiza la propiedad en FX thread
	        Platform.runLater(() -> setCurrentSong(findMusic(musicIndex)));
	        
	        this.musicInputStream = AudioSystem.getAudioInputStream(musicPath);
	        this.currentMusic = AudioSystem.getClip();
	        this.currentMusic.open(musicInputStream);
	        
	        this.currentMusic.addLineListener(event -> {
	            if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
	                if (this.currentMusic.getMicrosecondPosition() >= this.currentMusic.getMicrosecondLength() - 1000) {
	                    Platform.runLater(() -> playNextSong());
	                }
	            }
	        });
	        
	        this.musicVolController = (FloatControl)this.currentMusic.getControl(FloatControl.Type.MASTER_GAIN);
	        this.musicVolController.setValue(this.musicVolumedB);
	        
	        this.currentMusic.start();
	        this.musicStatus = "Playing";
	    } catch (Exception ex) {
	        System.out.println("Error with playing music.");
	        ex.printStackTrace();
	    }
	}

	
	public void playNextSong() {
	    try {
	        musicIndex++;
	        if (musicIndex == 3 && !model.getTheme().contains("Christmas")) musicIndex++;
	        if (musicIndex == 4 && !model.getTheme().contains("Paraguay")) musicIndex++;
	        // Reset to start if reached end
	        if (musicIndex >= musicPaths.length) {
	            musicIndex = 0;
	        }

	        // Play next track
	        playMusic(null); // we ignore name now, index determines track
	    }
	    catch (Exception ex) {
	        ex.printStackTrace();
	    }
	}
	
	public void playPreviousSong() {
	    try {
	        // Move to next index
	        musicIndex--;
	        
	        // Reset to start if reached end
	        if (musicIndex < 0 ) {
	            musicIndex = musicPaths.length-1;
	            if (musicIndex == 4 && !model.getTheme().contains("Paraguay")) musicIndex--;
	        }
	        
	        if (musicIndex == 3 && !model.getTheme().contains("Christmas")) musicIndex--;
	        // Play next track
	        playMusic(null); // we ignore name now, index determines track
	    }
	    catch (Exception ex) {
	        ex.printStackTrace();
	    }
	}

	
	//PLAY SOUND
	public void playSound(String name) 
			throws UnsupportedAudioFileException,
	        IOException, LineUnavailableException 
	{
		try {
			String filePath = findSound(name);
			
			// updates audioInputStream object
			this.audioInputStream = 
	                AudioSystem.getAudioInputStream(new File(filePath).getAbsoluteFile());
	        
	        // updates clip reference
			this.audio = AudioSystem.getClip();
	        
	        // open audioInputStream to the clip
			this.audio.open(audioInputStream);
	        
			//Configure volume
			this.audioVolController = (FloatControl)this.audio.getControl(FloatControl.Type.MASTER_GAIN);
			this.audioVolController.setValue(this.audioVolumedB);
			
	        // play the audio
			this.audio.start();
        } 
		
		catch (Exception ex) {
        	System.out.println("Error with playing sound.");
            ex.printStackTrace();
        }
	}
		
	//PAUSE MUSIC
	public void pauseMusic() 
			throws UnsupportedAudioFileException,
	        IOException, LineUnavailableException 
	{
		// Verifies if music has already been paused or stopped
		if (this.musicStatus.equals("Paused")) 
        {
            System.out.println("Music is already paused");
            return;
        } else if (this.musicStatus.equals("Stopped")) {
        	System.out.println("No music playing");
            return;
        }
		
		// Obtains current music frame and stops it
        this.currentMusicFrame = this.currentMusic.getMicrosecondPosition();
        this.currentMusic.stop();
        this.musicStatus = "Paused";
	}
	
	//RESUME MUSIC
	public void resumeMusic() 
			throws UnsupportedAudioFileException,
	        IOException, LineUnavailableException 
	{
		// Verifies if music is still playing or stopped
		if (this.musicStatus.equals("Playing")) 
        {
            System.out.println("Music is already playing");
            return;
        } else if (this.musicStatus.equals("Stopped")) {
        	System.out.println("No music playing");
            return;
        }
		
		// Using the saved music frame, resumes the music
		this.currentMusic.setMicrosecondPosition(this.currentMusicFrame);
        this.currentMusic.start();
        this.musicStatus = "Playing";
	}

	//STOP MUSIC
	public void stopMusic() 
			throws UnsupportedAudioFileException,
	        IOException, LineUnavailableException 
	{
		//Verifies if there's music playing
		if (this.musicStatus.equals("Stopped")) 
        {
            System.out.println("No music playing");
            return;
        }
		
		//Stops the music
		this.currentMusic.stop();
		this.currentMusic.close();
		this.musicStatus = "Stopped";
	}
	
	//GENERAL VOLUME
	//Set Volume to specific value
	public void setGeneralVolume(int vol) /*vol can be from 0 to 10*/ {
		//Checks if valid value
		if (vol < 0 || vol > 10) return;
		
		//Edits volume
		this.generalVolume = vol;
		
		double t = vol / 10f;  // 0.0 to 1.0
		this.maxDb = -60 + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (0 - -60));
		
		System.out.println(generalVolume);
		
		this.upDownMusicVolume(0);
		this.upDownSoundVolume(0);
	}
	
	//Up/Down Volume
	public void upDownGeneralVolume(int PosNeg) /*-1 for Volume Down, 0 to update Volume, 1 for Volume Up*/ {
		//Checks if reached max or min
		if (PosNeg > 0 && this.generalVolume == 10) return;
		else if (PosNeg < 0 && this.generalVolume == 0) return;
		
		//Edits volume
		this.generalVolume += PosNeg;
		double t = this.generalVolume / 10f;  // 0.0 to 1.0
		this.maxDb = -60 + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (0 - -60));
		
		this.upDownMusicVolume(0);
		this.upDownSoundVolume(0);
	}

	//MUSIC VOLUME
	//Set Volume to specific value
	public void setMusicVolume(int vol) /*vol can be from 0 to 10*/ {
		//Checks if valid value
		if (vol < 0 || vol > 10) return;
		
		//Edits volume
		this.musicVolume = vol;
		double t = vol / 10f;  // 0.0 to 1.0
		this.musicVolumedB = minDb + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (maxDb - minDb));

		System.out.println(musicVolume);
		//Verifies if there's music playing
		if (this.musicStatus.equals("Stopped")) return;
		
		//Changes current music volume, taking into account general volume
		this.musicVolController.setValue(this.musicVolumedB);
	}
	
	//Up/Down Volume
	public void upDownMusicVolume(int PosNeg) /*-1 for Volume Down, 0 to update Volume, 1 for Volume Up*/ {
		//Checks if reached max or min
		if (PosNeg > 0 && this.musicVolume == 10) return;
		else if (PosNeg < 0 && this.musicVolume == 0) return;
		
		//Edits volume
		this.musicVolume += PosNeg;
		double t = this.musicVolume / 10f;  // 0.0 to 1.0
		this.musicVolumedB = minDb + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (maxDb - minDb));
		
		//Verifies if there's music playing
		if (this.musicStatus.equals("Stopped")) return;
		
		//Changes current music volume, taking into account general volume
		this.musicVolController.setValue(this.musicVolumedB); 
	}
	
	//SOUND VOLUME
	//Set Volume to specific value
	public void setSoundVolume(int vol) /*vol can be from 0 to 10*/ {
		//Checks if valid value
		if (vol < 0 || vol > 10) return;
		
		//Edits volume
		this.audioVolume = vol;
		double t = vol / 10f;  // 0.0 to 1.0
		this.audioVolumedB = minDb + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (maxDb - minDb));
	}
		
	//Up/Down Volume
	public void upDownSoundVolume(int PosNeg) /*-1 for Volume Down, 0 to update Volume, 1 for Volume Up*/ {
		//Checks if reached max or min
		if (PosNeg > 0 && this.audioVolume == 10) return;
		else if (PosNeg < 0 && this.audioVolume == 0) return;
		
		//Edits volume
		this.audioVolume += PosNeg;
		double t = this.audioVolume / 10f;  // 0.0 to 1.0
		this.audioVolumedB = minDb + (float)(Math.log10(1 + 9*t) / Math.log10(10) * (maxDb - minDb));
	}


}