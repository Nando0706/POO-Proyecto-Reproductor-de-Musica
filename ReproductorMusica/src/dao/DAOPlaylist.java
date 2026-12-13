package dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

import modelo.Playlist;

// DAO: solo guarda y carga las playlists en data/playlists.json
public class DAOPlaylist {
	private Path archivo = Paths.get("data", "playlists.json");
	private Gson gson = new Gson(); // convierte objetos a JSON y JSON a objetos

	public List<Playlist> cargar() {
		List<Playlist> playlists = new ArrayList<>();
		if (!Files.exists(archivo)) {
			return playlists; // la primera vez todavía no hay archivo
		}
		try {
			String json = Files.readString(archivo);
			for (Playlist playlist : gson.fromJson(json, Playlist[].class)) {
				playlists.add(playlist);
			}
		} catch (Exception e) {
			System.err.println("Error al cargar las playlists: " + e.getMessage());
		}
		return playlists;
	}

	public void guardar(List<Playlist> playlists) {
		try {
			Files.createDirectories(archivo.getParent());
			Files.writeString(archivo, gson.toJson(playlists));
		} catch (IOException e) {
			System.err.println("Error al guardar las playlists: " + e.getMessage());
		}
	}
}
