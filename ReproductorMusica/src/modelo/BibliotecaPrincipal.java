package modelo;

import java.util.ArrayList;
import java.util.List;

// Contiene todas las canciones (heredado de Coleccion) y todas las playlists
public class BibliotecaPrincipal extends Coleccion {
	private List<Playlist> playlists;

	public BibliotecaPrincipal() {
		super("Biblioteca");
		this.playlists = new ArrayList<>();
	}

	@Override
	public String getTitulo() {
		return "Todas las canciones (" + canciones.size() + ")";
	}

	// Devuelve false si ya existe una playlist con ese nombre
	public boolean agregarPlaylist(Playlist nueva) {
		for (Playlist playlist : playlists) {
			if (playlist.getNombre().equalsIgnoreCase(nueva.getNombre())) {
				return false;
			}
		}
		playlists.add(nueva);
		return true;
	}

	public void eliminarPlaylist(Playlist playlist) {
		playlists.remove(playlist);
	}

	public List<Playlist> getPlaylists() {
		return playlists;
	}

	// Arma los álbumes juntando las canciones que tienen el mismo nombre de álbum
	public List<Album> getAlbumes() {
		List<Album> albumes = new ArrayList<>();
		for (Cancion cancion : canciones) {
			Album album = buscarAlbum(albumes, cancion.getAlbum());
			if (album == null) {
				album = new Album(cancion.getAlbum());
				albumes.add(album);
			}
			album.agregarCancion(cancion);
		}
		return albumes;
	}

	// Devuelve null si todavía no hay un álbum con ese nombre
	private Album buscarAlbum(List<Album> albumes, String nombreAlbum) {
		for (Album album : albumes) {
			if (album.getNombre().equalsIgnoreCase(nombreAlbum)) {
				return album;
			}
		}
		return null;
	}
}
