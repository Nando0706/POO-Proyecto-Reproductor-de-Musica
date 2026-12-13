package util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;

import modelo.Cancion;

// Lee los archivos .mp3 y los convierte en objetos Cancion
public class LectorMetadatos {
	private Logger logger = Logger.getLogger("org.jaudiotagger");

	public LectorMetadatos() {
		logger.setLevel(Level.OFF); // la librería imprime demasiados mensajes
	}

	// Busca los .mp3 de una carpeta y de sus subcarpetas
	public List<Cancion> leerCarpeta(File carpeta) {
		List<Cancion> canciones = new ArrayList<>();
		File[] archivos = carpeta.listFiles();
		if (archivos == null) {
			return canciones; // no es carpeta o no hay permiso para leerla
		}
		for (File archivo : archivos) {
			if (archivo.isDirectory()) {
				canciones.addAll(leerCarpeta(archivo)); // recursividad
			} else if (archivo.getName().toLowerCase().endsWith(".mp3")) {
				Cancion cancion = leerCancion(archivo);
				if (cancion != null) {
					canciones.add(cancion);
				}
			}
		}
		return canciones;
	}

	private Cancion leerCancion(File archivo) {
		try {
			AudioFile audio = AudioFileIO.read(archivo);
			int duracion = audio.getAudioHeader().getTrackLength();
			Tag tag = audio.getTag(); // datos escritos dentro del mp3

			String nombre = leerDato(tag, FieldKey.TITLE, archivo.getName());
			String artista = leerDato(tag, FieldKey.ARTIST, "Artista desconocido");
			String album = leerDato(tag, FieldKey.ALBUM, "Álbum desconocido");

			return new Cancion(nombre, artista, album, duracion, archivo.getAbsolutePath());
		} catch (Exception e) {
			System.err.println("No se pudo leer " + archivo.getName() + ": " + e.getMessage());
			return null;
		}
	}

	// Devuelve el dato pedido, o el valor por defecto si el archivo no lo tiene
	private String leerDato(Tag tag, FieldKey campo, String valorPorDefecto) {
		if (tag == null || tag.getFirst(campo).isBlank()) {
			return valorPorDefecto;
		}
		return tag.getFirst(campo).trim();
	}
}
