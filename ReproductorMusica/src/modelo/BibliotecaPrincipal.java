package modelo;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import gestores.DAOBiblioteca;
import util.LectorMetadatos;

public class BibliotecaPrincipal extends Coleccion {
	private static final Set<String> EXTENSIONES_SOPORTADAS = Set.of(".mp3", ".flac");

	private DAOBiblioteca gestorBiblioteca;
	private LectorMetadatos lectorMetadatos;
	private List<String> rutas;
	private List<Album> albumes;
	private List<Playlist> playlists;
	private Map<String, Cancion> mapCanciones;

	public BibliotecaPrincipal(DAOBiblioteca gestorBiblioteca, LectorMetadatos lectorMetadatos) {
		super("Biblioteca Principal");
		this.gestorBiblioteca = gestorBiblioteca;
		this.lectorMetadatos = lectorMetadatos;
		this.rutas = new ArrayList<>();
		this.albumes = new ArrayList<>();
		this.playlists = new ArrayList<>();
		this.mapCanciones = new HashMap<>();
	}

	public BibliotecaPrincipal(DAOBiblioteca gestorBiblioteca, LectorMetadatos lectorMetadatos,
			List<String> rutasIniciales) {
		this(gestorBiblioteca, lectorMetadatos);
		//añadimos las rutas con las que se crea la biblioteca principal, si no hay rutas se usa el otro constructor
		if (rutasIniciales != null) {
			for (String ruta : rutasIniciales) {
				String normalizada = normalizarRuta(ruta);
				if (!normalizada.isEmpty() && !this.rutas.contains(normalizada)) {
					this.rutas.add(normalizada);
				}
			}
		}
	}

	public void inicializarBiblioteca() {
		//creamos las carpetas de datos
		//crea biblioteca.json
		gestorBiblioteca.crearCarpetas();
		//crea carpeta portada
		lectorMetadatos.inicializarCarpetaCache();

		// Cargar rutas guardadas y mezclar con las iniciales sin duplicar
		List<String> rutasGuardadas = gestorBiblioteca.cargarRutas();
		boolean rutasActualizadas = false;
		List<String> combinadas = new ArrayList<>();
		for (String ruta : rutasGuardadas) {
			String normalizada = normalizarRuta(ruta);
			if (!normalizada.isEmpty() && !combinadas.contains(normalizada)) {
				combinadas.add(normalizada);
			}
		}
		for (String ruta : this.rutas) {
			if (!combinadas.contains(ruta)) {
				combinadas.add(ruta);
				rutasActualizadas = true;
			}
		}
		this.rutas = combinadas;
		// guarda las rutas en un json
		if (rutasActualizadas) {
			gestorBiblioteca.guardarRutas(this.rutas);
		}
		// si hay cache de la biblioteca los cargar desde el json creado que es el cache, si no, limpia los arrays
		if (gestorBiblioteca.existeCacheBiblioteca()) {
			cargarCanciones();
		} else {
			this.canciones.clear();
			this.mapCanciones.clear();
		}
		// generamos los album y las playlist de acuerdo a los json en el caso de la playlist y en los album de acuerdo a los metadatos
		generarAlbum();
		cargarPlaylist();
	}

	// cargamos el cache
	public void cargarCanciones() {
		List<Cancion> cargadas = gestorBiblioteca.cargarBiblioteca();
		this.canciones.clear();
		this.mapCanciones.clear();

		for (Cancion cancion : cargadas) {
			// algun atributo de la cancion falla, lo igniramos y seguimos
			if (cancion == null || cancion.getPath() == null || cancion.getPath().isBlank()) {
				continue;
			}
			// normalizamos la ruta cargada y se la ponemos a la cancion que estamos leyendo ahora
			String rutaNormalizada = normalizarRuta(cancion.getPath());
			cancion.setPath(rutaNormalizada);
			// si el map de canciones no tiene esa ruta entonces la agregamos junto con la cancion
			// y la cancion la agregamos a la lista en memoria
			if (!this.mapCanciones.containsKey(rutaNormalizada)) {
				this.mapCanciones.put(rutaNormalizada, cancion);
				this.canciones.add(cancion);
			}
		}
		ordenarCancionesPorNombre();
	}

	public void sincronizarConDisco() {
		sincronizarConDisco(null);
	}

	// Sobrecarga con callback opcional para reportar progreso (útil con SwingWorker en el Controlador)
	// consumer progreso es solo para el swing recibe un dato y ejecuta una accion con ese dato
	// esta accion se define
	public void sincronizarConDisco(Consumer<String> progreso) {
		Set<String> rutasEnDisco = new HashSet<>();
		boolean huboCambios = false;
		// revisamos las rutas que hay de manera en la memoria cargada
		for (String rutaCarpeta : new ArrayList<>(this.rutas)) {
			Path carpeta = Paths.get(rutaCarpeta);
			// si no hay alguna es porque fue borrada la carpeta
			if (!Files.exists(carpeta) || !Files.isDirectory(carpeta)) {
				System.err.println("Ruta no encontrada o no es carpeta: " + rutaCarpeta);
				continue;
			}
			// releemos los archivos de la carpeta
			List<Path> archivosAudio = recolectarArchivosAudio(carpeta);
			for (Path archivo : archivosAudio) {
				String rutaNormalizada = normalizarRuta(archivo.toString());
				if (!rutasEnDisco.add(rutaNormalizada)) {
					continue; // Ya fue procesado por otra ruta que se traslapa
				}
				// si no hay esa ruta en el map se lee la cancion nueva y se agrega a la lista
				// se activa el booleano de que hubo cambios
				if (!this.mapCanciones.containsKey(rutaNormalizada)) {
					if (progreso != null) {
						progreso.accept("Leyendo: " + archivo.getFileName());
					}
					Cancion nueva = lectorMetadatos.extraerCancion(archivo.toFile());
					if (nueva != null) {
						nueva.setPath(rutaNormalizada);
						this.mapCanciones.put(rutaNormalizada, nueva);
						this.canciones.add(nueva);
						huboCambios = true;
					}
				}
			}
		}

		// Eliminar canciones que ya no existen en las rutas configuradas
		// si alguna ruta ya no esta en las rutasEnDisco las metemos al array
		List<String> rutasEliminadas = new ArrayList<>();
		for (String rutaCache : this.mapCanciones.keySet()) {
			if (!rutasEnDisco.contains(rutaCache)) {
				rutasEliminadas.add(rutaCache);
			}
		}
		// eliminamos las canciones de la lista y del map
		if (!rutasEliminadas.isEmpty()) {
			for (String rutaEliminada : rutasEliminadas) {
				Cancion eliminada = this.mapCanciones.remove(rutaEliminada);
				if (eliminada != null) {
					this.canciones.remove(eliminada);
				}
			}
			huboCambios = true;
		}

		// si hubo cambios ordenamos
		// guardamos el nuevo json
		// generamos album y las playlist las actualizamos
		if (huboCambios) {
			ordenarCancionesPorNombre();
			gestorBiblioteca.guardarBiblioteca(this.canciones);
			generarAlbum();
			sincronizarCancionesEnPlaylists();
		} 
		// si no hubo cambios solo se generan nuevamente los album
		else if (this.albumes.isEmpty() && !this.canciones.isEmpty()) {
			generarAlbum();
		}
		// unicamente para la vista
		if (progreso != null) {
			progreso.accept("Sincronización finalizada (" + this.canciones.size() + " canciones)");
		}
	}
	// generamos el album
	public void generarAlbum() {
		// map de album para guardar clave = nombreAlbum || artista y un objeto album
		Map<String, Album> mapaAlbumes = new LinkedHashMap<>();

		for (Cancion cancion : this.canciones) {
			if (cancion == null) {
				continue;
			}
			String nombreAlbum = (cancion.getAlbum() != null && !cancion.getAlbum().isBlank())
					? cancion.getAlbum().trim()
					: "Album Desconocido";
			String artistaPrincipal = obtenerArtistaPrincipal(cancion);
			String clave = (nombreAlbum + "||" + artistaPrincipal).toLowerCase();

			Album album = mapaAlbumes.get(clave);
			// si no habia esa clave creamos un objeto Album y lo agregamos al map junto a su clave
			if (album == null) {
				album = new Album(nombreAlbum, artistaPrincipal, cancion.getAnio(), cancion.getPathPortada());
				mapaAlbumes.put(clave, album);
			} else {
			// si habia, le asigamos la portada si es que tiene
				if ((album.getPortada() == null || album.getPortada().isBlank())
						&& cancion.getPathPortada() != null && !cancion.getPathPortada().isBlank()) {
					album.setPortada(cancion.getPathPortada());
				}
				// si el anio que se puso era cero por alguna razon lo cambiamos
				if (album.getAnio() == 0 && cancion.getAnio() > 0) {
					album.setAnio(cancion.getAnio());
				}
			}
			// agregamos la cancion al album
			album.agregarCancion(cancion);
		}
		// convertimos los valores del map que es el objeto album a un array
		// y lo asignamos a la lista de album de la biblioteca y lo ordenamos por nombre
		// si son iguales se ordena por artista
		this.albumes = new ArrayList<>(mapaAlbumes.values());
		this.albumes.sort(Comparator
				.comparing(Album::getNombre, String.CASE_INSENSITIVE_ORDER)
				.thenComparing(a -> a.getAutor() != null ? a.getAutor() : "", String.CASE_INSENSITIVE_ORDER));
	}
	
	public void cargarPlaylist() {
		List<Playlist> cargadas = gestorBiblioteca.cargarPlaylists();
		this.playlists = new ArrayList<>();
		// agarramnos las playlist del dao
		// osea si no hay el cache creado de la playlist practicamente no hace nada el for
		for (Playlist playlist : cargadas) {
			if (playlist == null) {
				continue;
			}
			// si el mapa de las canciones no esta vacio
			if (!this.mapCanciones.isEmpty()) {
				// actualizamos la playlist
				enlazarCancionesPlaylist(playlist);
			}
			// agregamos la playlist a la lista en memoria
			this.playlists.add(playlist);
		}
		// ordenamos por nombre
		this.playlists.sort(Comparator.comparing(Playlist::getNombre, String.CASE_INSENSITIVE_ORDER));
	}
	
	// creacion de la playlist
	public Playlist crearPlaylist(String nombre, String creador, String descripcion) {
		if (nombre == null || nombre.isBlank()) {
			return null;
		}
		
		String nombreLimpio = nombre.trim();
		for (Playlist existente : this.playlists) {
			// si existe una playlist con el mismo nombre se devuelve esa, y no crea otra
			if (existente.getNombre().equalsIgnoreCase(nombreLimpio)) {
				return existente;
			}
		}
		// si no se crea y se agrega y retorna la playlist nueva
		Playlist nueva = new Playlist(nombreLimpio, creador, descripcion);
		this.playlists.add(nueva);
		this.playlists.sort(Comparator.comparing(Playlist::getNombre, String.CASE_INSENSITIVE_ORDER));
		gestorBiblioteca.guardarPlaylist(nueva);
		return nueva;
	}

	public void agregarCancionAPlaylist(Playlist playlist, Cancion cancion) {
		if (playlist == null || cancion == null) {
			return;
		}
		playlist.agregarCancion(cancion);
		gestorBiblioteca.guardarPlaylist(playlist);
	}

	public void eliminarCancionDePlaylist(Playlist playlist, Cancion cancion) {
		if (playlist == null || cancion == null) {
			return;
		}
		playlist.eliminarCancion(cancion);
		gestorBiblioteca.guardarPlaylist(playlist);
	}

	public void guardarPlaylist(Playlist playlist) {
		if (playlist != null) {
			gestorBiblioteca.guardarPlaylist(playlist);
		}
	}

	public boolean eliminarPlaylist(Playlist playlist) {
		if (playlist == null) {
			return false;
		}
		boolean eliminadaMemoria = this.playlists.remove(playlist);
		boolean eliminadaDisco = gestorBiblioteca.eliminarPlaylist(playlist.getNombre());
		return eliminadaMemoria || eliminadaDisco;
	}

	public boolean agregarRuta(String ruta) {
		String normalizada = normalizarRuta(ruta);
		if (normalizada.isEmpty()) {
			return false;
		}
		Path carpeta = Paths.get(normalizada);
		if (!Files.exists(carpeta) || !Files.isDirectory(carpeta)) {
			return false;
		}
		if (this.rutas.contains(normalizada)) {
			return false;
		}
		this.rutas.add(normalizada);
		gestorBiblioteca.guardarRutas(this.rutas);
		return true;
	}

	public boolean eliminarRuta(String ruta) {
		String normalizada = normalizarRuta(ruta);
		if (this.rutas.remove(normalizada)) {
			gestorBiblioteca.guardarRutas(this.rutas);
			return true;
		}
		return false;
	}

	public Cancion buscarCancionPorRuta(String ruta) {
		return this.mapCanciones.get(normalizarRuta(ruta));
	}

	public List<Album> buscarAlbum(String texto) {
		List<Album> resultados = new ArrayList<>();
		if (texto == null || texto.isBlank()) {
			resultados.addAll(this.albumes);
			return resultados;
		}
		String busqueda = texto.toLowerCase().replaceAll("\\s+", "");
		for (Album album : this.albumes) {
			String nombre = (album.getNombre() != null) ? album.getNombre().toLowerCase().replaceAll("\\s+", "") : "";
			String autor = (album.getAutor() != null) ? album.getAutor().toLowerCase().replaceAll("\\s+", "") : "";
			if (nombre.contains(busqueda) || autor.contains(busqueda)) {
				resultados.add(album);
			}
		}
		return resultados;
	}

	public List<Playlist> buscarPlaylist(String texto) {
		List<Playlist> resultados = new ArrayList<>();
		if (texto == null || texto.isBlank()) {
			resultados.addAll(this.playlists);
			return resultados;
		}
		String busqueda = texto.toLowerCase().replaceAll("\\s+", "");
		for (Playlist playlist : this.playlists) {
			String nombre = (playlist.getNombre() != null) ? playlist.getNombre().toLowerCase().replaceAll("\\s+", "") : "";
			if (nombre.contains(busqueda)) {
				resultados.add(playlist);
			}
		}
		return resultados;
	}

	public List<String> getRutas() {
		return rutas;
	}

	public List<Album> getAlbumes() {
		return albumes;
	}

	public List<Playlist> getPlaylists() {
		return playlists;
	}
	// escaneo en disco en la carpeta dada
	private List<Path> recolectarArchivosAudio(Path carpetaRaiz) {
		List<Path> encontrados = new ArrayList<>();
		try {
			// walkFileTree es un metodo que recorre toda la carpeta y subcarpetas
			Files.walkFileTree(carpetaRaiz, new SimpleFileVisitor<Path>() {
				@Override
				// si encuentra un archivo revisa si soportado o no y lo agrega
				public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
					if (attrs.isRegularFile() && esArchivoSoportado(file)) {
						encontrados.add(file);
					}
					return FileVisitResult.CONTINUE;
				}
				
				// si no lo ignora
				@Override
				public FileVisitResult visitFileFailed(Path file, IOException exc) {
					// Ignora carpetas o archivos sin permiso de lectura en lugar de abortar el escaneo
					return FileVisitResult.CONTINUE;
				}
			});
		} catch (IOException e) {
			System.err.println("Error al recorrer carpeta " + carpetaRaiz + ": " + e.getMessage());
		}
		return encontrados;
	}

	// verifica la extension del archivo
	private boolean esArchivoSoportado(Path archivo) {
		String nombre = archivo.getFileName().toString().toLowerCase();
		int ultimoPunto = nombre.lastIndexOf('.');
		if (ultimoPunto < 0) {
			return false;
		}
		String extension = nombre.substring(ultimoPunto);
		return EXTENSIONES_SOPORTADAS.contains(extension);
	}

	private void sincronizarCancionesEnPlaylists() {
		for (Playlist playlist : this.playlists) {
			if (enlazarCancionesPlaylist(playlist)) {
				gestorBiblioteca.guardarPlaylist(playlist);
			}
		}
	}
	// actualizamos la playlist
	private boolean enlazarCancionesPlaylist(Playlist playlist) {
		List<Cancion> actualizadas = new ArrayList<>();
		boolean cambio = false;

		for (Cancion cancion : playlist.getCanciones()) {
			// si una cancion que habia es nula o no tiene path la ignoramos
			if (cancion == null || cancion.getPath() == null) {
				cambio = true;
				continue;
			}
			//buscamos la cancion en el map de las canciones
			Cancion enBiblioteca = this.mapCanciones.get(normalizarRuta(cancion.getPath()));
			// si estaba simplemente agregamos la cancion a la lista actualizada
			if (enBiblioteca != null) {
				actualizadas.add(enBiblioteca);
			} else {
				cambio = true;
			}
		}
		// acualizamos la lista que pasamos
		playlist.setCanciones(actualizadas);
		return cambio;
	}

	private void ordenarCancionesPorNombre() {
		this.canciones.sort(Comparator.comparing(
				c -> (c.getNombre() != null) ? c.getNombre() : "",
				String.CASE_INSENSITIVE_ORDER));
	}

	private String obtenerArtistaPrincipal(Cancion cancion) {
		if (cancion.getAutores() != null && !cancion.getAutores().isEmpty()) {
			String primero = cancion.getAutores().get(0);
			if (primero != null && !primero.isBlank()) {
				return primero.trim();
			}
		}
		return "Artista Desconocido";
	}
	
	// normaliza la ruta
	private String normalizarRuta(String ruta) {
		if (ruta == null || ruta.isBlank()) {
			return "";
		}
		try {
			return Paths.get(ruta).toAbsolutePath().normalize().toString();
		} catch (Exception e) {
			return ruta.trim();
		}
	}
}
