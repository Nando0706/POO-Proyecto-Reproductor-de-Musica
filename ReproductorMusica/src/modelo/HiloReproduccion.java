package modelo;

import java.io.File;
import java.io.FileInputStream;

import javazoom.jl.player.Player;

// Reproduce UNA canción en un hilo aparte, para que la ventana no se congele.
// volatile: hace que un hilo vea de inmediato los cambios que hizo el otro.
public class HiloReproduccion extends Thread {
	private Cancion cancion;
	private int segundoInicio; // 0 para empezar desde el principio
	private volatile boolean pausado;
	private volatile boolean detenido;
	private volatile boolean terminado; // la canción llegó al final
	private volatile boolean fallo; // el archivo no se pudo reproducir
	private volatile int segundos;

	public HiloReproduccion(Cancion cancion, int segundoInicio) {
		this.cancion = cancion;
		this.segundoInicio = segundoInicio;
		this.segundos = segundoInicio;
	}

	// Este código se ejecuta al llamar a start()
	@Override
	public void run() {
		try (FileInputStream archivo = new FileInputStream(cancion.getPath())) {
			if (segundoInicio > 0) {
				archivo.skip(calcularBytes());
			}
			Player player = new Player(archivo);
			boolean quedaMusica = true;

			// Un MP3 está dividido en pedacitos llamados frames.
			// Tocamos uno por uno; si está en pausa, solo esperamos.
			while (quedaMusica && !detenido) {
				if (pausado) {
					Thread.sleep(100);
				} else {
					quedaMusica = player.play(1);
					segundos = segundoInicio + player.getPosition() / 1000;
				}
			}
			player.close();
			terminado = !detenido;
		} catch (Exception e) {
			System.err.println("Error al reproducir " + cancion.getPath() + ": " + e.getMessage());
			fallo = true;
		}
	}

	// Regla de tres: si la canción completa ocupa todo el archivo,
	// ¿cuántos bytes ocupa hasta el segundo en que queremos empezar?
	private long calcularBytes() {
		long tamanio = new File(cancion.getPath()).length();
		return tamanio * segundoInicio / cancion.getDuracion();
	}

	public void setPausado(boolean pausado) {
		this.pausado = pausado;
	}

	public boolean isPausado() {
		return pausado;
	}

	public void detener() {
		detenido = true;
	}

	public boolean isTerminado() {
		return terminado;
	}

	public boolean isFallo() {
		return fallo;
	}

	public int getSegundos() {
		return segundos;
	}
}
