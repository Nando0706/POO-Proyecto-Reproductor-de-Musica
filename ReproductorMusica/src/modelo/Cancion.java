package modelo;

// Guarda los datos de una canción
public class Cancion {
	private String nombre;
	private String artista;
	private String album;
	private int duracion; // en segundos
	private String path; // ruta del archivo .mp3

	public Cancion(String nombre, String artista, String album, int duracion, String path) {
		this.nombre = nombre;
		this.artista = artista;
		this.album = album;
		this.duracion = duracion;
		this.path = path;
	}

	public String getNombre() {
		return nombre;
	}

	public String getArtista() {
		return artista;
	}

	public String getAlbum() {
		return album;
	}

	public int getDuracion() {
		return duracion;
	}

	public String getPath() {
		return path;
	}
}
