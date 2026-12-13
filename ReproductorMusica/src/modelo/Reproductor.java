package modelo;

import java.util.ArrayList;
import java.util.List;

// Maneja la cola de canciones: cuál suena, la siguiente y la anterior
public class Reproductor {
	private List<Cancion> cola;
	private int posicion; // lugar de la canción actual dentro de la cola
	private HiloReproduccion hilo; // null cuando no hay nada cargado

	public Reproductor() {
		this.cola = new ArrayList<>();
		this.posicion = 0;
	}

	// Recibe la lista que se va a escuchar y desde qué canción empezar
	public void reproducir(List<Cancion> canciones, int posicion) {
		this.cola = new ArrayList<>(canciones);
		this.posicion = posicion;
		iniciarCancion();
	}

	private void iniciarCancion() {
		detener();
		hilo = new HiloReproduccion(getCancionActual().getPath());
		hilo.start();
	}

	public void detener() {
		if (hilo != null) {
			hilo.detener();
			hilo = null;
		}
	}

	// Si está sonando la pausa, y si está en pausa la continúa
	public void pausarOContinuar() {
		if (hilo != null) {
			hilo.setPausado(!hilo.isPausado());
		}
	}

	// Al llegar al final de la cola vuelve a la primera
	public void siguiente() {
		if (cola.isEmpty()) {
			return;
		}
		posicion++;
		if (posicion == cola.size()) {
			posicion = 0;
		}
		iniciarCancion();
	}

	// Si está en la primera pasa a la última
	public void anterior() {
		if (cola.isEmpty()) {
			return;
		}
		posicion--;
		if (posicion < 0) {
			posicion = cola.size() - 1;
		}
		iniciarCancion();
	}

	// Devuelve null si todavía no se ha reproducido nada
	public Cancion getCancionActual() {
		if (cola.isEmpty()) {
			return null;
		}
		return cola.get(posicion);
	}

	public boolean hayCancionCargada() {
		return hilo != null;
	}

	public boolean estaSonando() {
		return hilo != null && !hilo.isPausado();
	}

	public boolean cancionTerminada() {
		return hilo != null && hilo.isTerminado();
	}

	public boolean huboFallo() {
		return hilo != null && hilo.isFallo();
	}

	public int getSegundos() {
		if (hilo == null) {
			return 0;
		}
		return hilo.getSegundos();
	}
}
