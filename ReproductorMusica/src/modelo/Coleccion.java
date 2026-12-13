package modelo;

import java.util.ArrayList;
import java.util.List;

// Clase padre de todo lo que contiene canciones: la biblioteca, las playlists y los álbumes
public abstract class Coleccion {
	protected String nombre;
	protected List<Cancion> canciones;

	public Coleccion(String nombre) {
		this.nombre = nombre;
		this.canciones = new ArrayList<>();
	}

	// Cada clase hija decide qué título se muestra en la ventana
	public abstract String getTitulo();

	// Agrega la canción si no estaba. Devuelve false si ya existía
	public boolean agregarCancion(Cancion nueva) {
		for (Cancion cancion : canciones) {
			if (cancion.getPath().equals(nueva.getPath())) {
				return false;
			}
		}
		canciones.add(nueva);
		return true;
	}

	public void eliminarCancion(Cancion cancion) {
		canciones.remove(cancion);
	}

	// Busca el texto en el nombre, el artista o el álbum
	public List<Cancion> buscarCancion(String texto) {
		List<Cancion> encontradas = new ArrayList<>();
		String busqueda = texto.trim().toLowerCase();
		for (Cancion cancion : canciones) {
			if (cancion.getNombre().toLowerCase().contains(busqueda)
					|| cancion.getArtista().toLowerCase().contains(busqueda)
					|| cancion.getAlbum().toLowerCase().contains(busqueda)) {
				encontradas.add(cancion);
			}
		}
		return encontradas;
	}

	public String getNombre() {
		return nombre;
	}

	public List<Cancion> getCanciones() {
		return canciones;
	}

	// JList usa toString() para saber qué texto mostrar
	@Override
	public String toString() {
		return getTitulo();
	}
}
