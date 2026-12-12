package modelo;

import java.util.List;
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
		// TODO Auto-generated constructor stub
	}

}
