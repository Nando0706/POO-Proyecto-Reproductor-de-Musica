package modelo;

import java.io.FileInputStream;

import javazoom.jl.player.Player;

// Reproduce UNA canción en un hilo aparte, para que la ventana no se congele.
// volatile: hace que un hilo vea de inmediato los cambios que hizo el otro.
public class HiloReproduccion extends Thread {
	private String path;
	private volatile boolean pausado;
	private volatile boolean detenido;
	private volatile boolean terminado; // la canción llegó al final
	private volatile boolean fallo; // el archivo no se pudo reproducir
	private volatile int segundos;

	public HiloReproduccion(String path) {
		this.path = path;
	}

	// Este código se ejecuta al llamar a start()
	@Override
	public void run() {
		try (FileInputStream archivo = new FileInputStream(path)) {
			Player player = new Player(archivo);
			boolean quedaMusica = true;

			// Un MP3 está dividido en pedacitos llamados frames.
			// Tocamos uno por uno; si está en pausa, solo esperamos.
			while (quedaMusica && !detenido) {
				if (pausado) {
					Thread.sleep(100);
				} else {
					quedaMusica = player.play(1);
					segundos = player.getPosition() / 1000;
				}
			}
			player.close();
			terminado = !detenido;
		} catch (Exception e) {
			System.err.println("Error al reproducir " + path + ": " + e.getMessage());
			fallo = true;
		}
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
