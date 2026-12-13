package modelo;

import gestores.DAOActividad;
import gestores.GestorActividad;

public class RastreadorScrobble {
	private static final float DURACION_MINIMA_SEGUNDOS = 30.0f;
    private static final int MAXIMO_SEGUNDOS = 240;
	private Cancion cancionActual;
	private int tiempoAcumulado;
	private boolean registrado;
	private GestorActividad gestor;
	
	public RastreadorScrobble(GestorActividad gestor) {
		this.gestor=gestor;
		// TODO Auto-generated constructor stub
	}
	public void iniciarPista(Cancion cancion) {
		this.cancionActual=cancion;
		tiempoAcumulado=0;
		registrado=false;
		if (cancion != null && gestor != null) {
            gestor.notificarReproduccion(cancionActual);
        }
		
	}
	public void acumularTiempo(int tiempo) {
	        if (cancionActual == null || registrado || tiempo <= 0) {
	            return;
	        }

	        // Regla 1: Canciones menores a 30 segundos no se scrobblean
	        if (cancionActual.getDuracion() < DURACION_MINIMA_SEGUNDOS) {
	            return;
	        }

	        tiempoAcumulado += tiempo;

	        // Regla 2: Meta = 50% de la canción o 240 segundos (4 min), lo que ocurra primero
	        int metaSegundos = Math.min((int) (cancionActual.getDuracion() * 0.5f), MAXIMO_SEGUNDOS);

	        if (tiempoAcumulado >= metaSegundos) {
	            registrado = true;
	            if (gestor != null) {
	                gestor.registrarCancionActual(cancionActual);
	            }
	        }
	}
	
	public void reiniciar() {
        this.cancionActual = null;
        this.tiempoAcumulado = 0;
        this.registrado = false;
    }
	
	public int getTiempoAcumulado() {
		return tiempoAcumulado;
	}
	public void setTiempoAcumulado(int tiempoAcumulado) {
		this.tiempoAcumulado = tiempoAcumulado;
	}
	public boolean isRegistrado() {
		return registrado;
	}
	public void setRegistrado(boolean registrado) {
		this.registrado = registrado;
	}
	
}
