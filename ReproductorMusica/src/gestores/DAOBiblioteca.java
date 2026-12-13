package gestores;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import modelo.Cancion;
import modelo.Playlist;

// DAO: Guarda y carga objetos del disco
// Este archivo guarda y carga biblioteca, rutas de escaneo y playlists en archivos JSON
public class DAOBiblioteca {
	private final Path rutaBiblioteca;
	private final Path rutaRutas;
	private final Path rutaPlaylist;
	private final Gson gson;

	// Recibe una carpeta base y define las rutas dentro de ella:
	// - biblioteca.json (caché de canciones)
	// - rutas.json (carpetas de música configuradas)
	// - playlist/ (un archivo .json por cada playlist)
	public DAOBiblioteca(String rutaBase) {
		this.rutaBiblioteca = Paths.get(rutaBase, "biblioteca.json");
		this.rutaRutas = Paths.get(rutaBase, "rutas.json");
		this.rutaPlaylist = Paths.get(rutaBase, "playlist");
		this.gson = new GsonBuilder().setPrettyPrinting()
				.registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
						new JsonPrimitive(src.toString()))
				.registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
						LocalDate.parse(json.getAsString()))
				.create();
	}

	// Revisa si el archivo de la biblioteca ya existe
	public boolean existeCacheBiblioteca() {
		return Files.exists(rutaBiblioteca) && Files.isRegularFile(rutaBiblioteca);
	}

	// Crea las carpetas necesarias si no existen
	public void crearCarpetas() {
		try {
			if (rutaBiblioteca.getParent() != null) {
				Files.createDirectories(rutaBiblioteca.getParent());
			}
			Files.createDirectories(rutaPlaylist);
		} catch (IOException e) {
			System.err.println("Error al crear carpetas de biblioteca o playlist: " + e.getMessage());
		}
	}

	// Lee el archivo JSON y lo convierte en una List<Cancion>
	// Si no existe o falla devuelve una lista vacía
	public List<Cancion> cargarBiblioteca() {
		if (!existeCacheBiblioteca()) {
			return new ArrayList<>();
		}
		try {
			String json = Files.readString(rutaBiblioteca, StandardCharsets.UTF_8);
			Type lista = new TypeToken<List<Cancion>>() {}.getType();
			List<Cancion> canciones = gson.fromJson(json, lista);
			return (canciones != null) ? canciones : new ArrayList<>();
		} catch (Exception e) {
			System.err.println("Error al cargar biblioteca.json: " + e.getMessage());
			return new ArrayList<>();
		}
	}

	// Convierte la lista de canciones a JSON y la escribe en el archivo de forma segura
	public void guardarBiblioteca(List<Cancion> canciones) {
		try {
			if (rutaBiblioteca.getParent() != null) {
				Files.createDirectories(rutaBiblioteca.getParent());
			}
			Path temp = rutaBiblioteca.resolveSibling("biblioteca.json.tmp");
			Files.writeString(temp, gson.toJson(canciones), StandardCharsets.UTF_8);
			Files.move(temp, rutaBiblioteca, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("Error al guardar biblioteca.json: " + e.getMessage());
		}
	}

	// Lee las rutas de carpetas de música guardadas en rutas.json
	public List<String> cargarRutas() {
		if (!Files.exists(rutaRutas) || !Files.isRegularFile(rutaRutas)) {
			return new ArrayList<>();
		}
		try {
			String json = Files.readString(rutaRutas, StandardCharsets.UTF_8);
			Type lista = new TypeToken<List<String>>() {}.getType();
			List<String> rutas = gson.fromJson(json, lista);
			return (rutas != null) ? rutas : new ArrayList<>();
		} catch (Exception e) {
			System.err.println("Error al cargar rutas.json: " + e.getMessage());
			return new ArrayList<>();
		}
	}

	// Guarda las rutas de carpetas de música en rutas.json
	public void guardarRutas(List<String> rutas) {
		try {
			if (rutaRutas.getParent() != null) {
				Files.createDirectories(rutaRutas.getParent());
			}
			Path temp = rutaRutas.resolveSibling("rutas.json.tmp");
			Files.writeString(temp, gson.toJson(rutas), StandardCharsets.UTF_8);
			Files.move(temp, rutaRutas, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("Error al guardar rutas.json: " + e.getMessage());
		}
	}

	// Guarda una playlist en su propio archivo .json dentro de la carpeta playlist/
	public void guardarPlaylist(Playlist playlist) {
		if (playlist == null || playlist.getNombre() == null || playlist.getNombre().isBlank()) {
			return;
		}
		try {
			Files.createDirectories(rutaPlaylist);
			Path archivoDestino = obtenerRutaArchivoPlaylist(playlist.getNombre());
			Path temp = archivoDestino.resolveSibling(archivoDestino.getFileName().toString() + ".tmp");
			Files.writeString(temp, gson.toJson(playlist), StandardCharsets.UTF_8);
			Files.move(temp, archivoDestino, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			System.err.println("Error al guardar playlist '" + playlist.getNombre() + "': " + e.getMessage());
		}
	}

	// Carga todas las playlists (.json) que existan dentro de la carpeta playlist/
	public List<Playlist> cargarPlaylists() {
		List<Playlist> playlists = new ArrayList<>();
		if (!Files.exists(rutaPlaylist) || !Files.isDirectory(rutaPlaylist)) {
			return playlists;
		}

		try (Stream<Path> archivos = Files.list(rutaPlaylist)) {
			archivos.filter(Files::isRegularFile)
					.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
					.forEach(archivo -> {
						try {
							String json = Files.readString(archivo, StandardCharsets.UTF_8);
							Playlist playlist = gson.fromJson(json, Playlist.class);
							if (playlist != null) {
								if (playlist.getCanciones() == null) {
									playlist.setCanciones(new ArrayList<>());
								}
								playlists.add(playlist);
							}
						} catch (Exception e) {
							System.err.println("Error al cargar playlist " + archivo.getFileName() + ": " + e.getMessage());
						}
					});
		} catch (IOException e) {
			System.err.println("Error al listar carpeta de playlists: " + e.getMessage());
		}

		return playlists;
	}

	// Elimina el archivo .json de una playlist por su nombre
	public boolean eliminarPlaylist(String nombrePlaylist) {
		if (nombrePlaylist == null || nombrePlaylist.isBlank()) {
			return false;
		}
		try {
			Path archivoDestino = obtenerRutaArchivoPlaylist(nombrePlaylist);
			return Files.deleteIfExists(archivoDestino);
		} catch (IOException e) {
			System.err.println("Error al eliminar playlist '" + nombrePlaylist + "': " + e.getMessage());
			return false;
		}
	}

	private Path obtenerRutaArchivoPlaylist(String nombrePlaylist) {
		String nombreSeguro = nombrePlaylist.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
		if (nombreSeguro.isEmpty()) {
			nombreSeguro = "playlist_sin_nombre";
		}
		return rutaPlaylist.resolve(nombreSeguro + ".json");
	}
}
