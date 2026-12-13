package modelo;

import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer;
import javazoom.jl.player.Player;

public class Reproductor {
	private List<Cancion> colaReproduccion;
	private Cancion cancionActual;
	private boolean play;
	private Timer relojReproductor;
	private RastreadorScrobble scrobble;
	
	
	
	public Reproductor() {
        this.colaReproduccion = new ArrayList<>();
        this.cancionActual = null; 
        this.play = false;
        this.relojReproductor = new Timer(1000, null); //Actualiza cada segundo el Timer 
        this.scrobble = new RastreadorScrobble(); 
    }

	public Reproductor(Cancion cancion) { //Llama al constructor sin parámetros.
        this();
        if (cancion != null) {
            this.colaReproduccion.add(cancion);
            this.cancionActual = cancion;
        }
    }

	public Reproductor(List<Cancion> listaParaReproducir) {
        this(); 
        if (listaParaReproducir != null && !listaParaReproducir.isEmpty()) {//¿La lista existe y si si, tiene músicas?
            this.colaReproduccion.addAll(listaParaReproducir);
            this.cancionActual = this.colaReproduccion.get(0);
        }
    }

	public 

	

}
