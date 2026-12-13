package modelo;

import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer;
import javazoom.jl.player.Player;

public class Reproductor {
	private List<Cancion> colaReproduccion;
	private Cancion cancionActual;
	private String modoReproduccion;
	private boolean play;
	private double volumen;
	private Timer relojReproductor;
	private RastreadorScrobble scrobble;
	
	
	
	public Reproductor() {
        this.colaReproduccion = new ArrayList<>();
        this.cancionActual = null;
        this.modoReproduccion = "No sé que poner aquí"; 
        this.play = false;
        this.volumen = 1.0; 
        this.relojReproductor = new Timer(1000, null); //Actualiza cada segundo el Timer 
        this.scrobble = new RastreadorScrobble(); 
    }

	public 

	

}
