package util;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;

import modelo.Cancion;

public class LectorMetadatos {
	private String rutaCachePortadas;
	public LectorMetadatos (String carpetaCachePortadas){
		this.rutaCachePortadas=carpetaCachePortadas;
		Logger.getLogger("org.jaudiotagger").setLevel(Level.OFF);
	}
	
	public void inicializarCarpetaCache() {
		try {
			Files.createDirectories(Paths.get(rutaCachePortadas));
		}
		catch(Exception e) {
			System.err.println("Error al crear carpeta de caché para portadas: " + e.getMessage());
		}
	}
	
	public Cancion extraerCancion(File cancion) {
		if (cancion == null || !cancion.exists() || !cancion.isFile()) {
            return null;
        }
		try {
			Cancion cancionExtraida = new Cancion();
			AudioFile audioFile=AudioFileIO.read(cancion);
			AudioHeader header = audioFile.getAudioHeader();
            Tag tag = audioFile.getTag();
            
            if (header!=null) {
            	cancionExtraida.setDuracion((float) header.getTrackLength());
            }
            else cancionExtraida.setDuracion(0.f);
            // por si no tiene etiquetas se le pone el nombre del archivo
            String nombreArchivoSinExt = getNombreSinExtension(cancion.getName());
            cancionExtraida.setNombre(nombreArchivoSinExt);
            String tituloTag;
            String albumFinal = "Album Desconocido";
			String anioTag;
			String lyricsTag = "";
			List<String> autores = new ArrayList<>();
			cancionExtraida.setPath(cancion.getAbsolutePath());
			cancionExtraida.setAnio(0);
        	cancionExtraida.setLyrics(lyricsTag);
        	cancionExtraida.setAlbum(albumFinal);
        	cancionExtraida.setPathPortada("");
			
		
            if (tag != null) {
            	tituloTag = tag.getFirst(FieldKey.TITLE);
            	if (tituloTag != null && !tituloTag.isBlank()) {
                    cancionExtraida.setNombre(tituloTag.trim());
                }
            	String albumTag = tag.getFirst(FieldKey.ALBUM);
                if (albumTag != null && !albumTag.isBlank()) {
                    albumFinal = albumTag.trim();
                    cancionExtraida.setAlbum(albumFinal);
                }
                anioTag = String.valueOf(extraerAnio(tag.getFirst(FieldKey.YEAR)));
                if (anioTag != null && !anioTag.isBlank()) {
                    cancionExtraida.setAnio(Integer.parseInt(anioTag));
                }
                autores = extraerAutores(tag);
                if (!autores.isEmpty()) {
                	cancionExtraida.setAutores(autores);
                } else {
                	autores.add("Artista Desconocido");
                	cancionExtraida.setAutores(autores);
                }
                
                lyricsTag = tag.getFirst(FieldKey.LYRICS);
                if (lyricsTag != null && !lyricsTag.isBlank()) {
                    cancionExtraida.setLyrics(lyricsTag);
                }
                
                String clave;
                if ("Album Desconocido".equalsIgnoreCase(albumFinal)) {
                    clave = autores.get(0) + "_" + albumFinal + "_" + nombreArchivoSinExt;
                } else {
                    clave = autores.get(0) + "_" + albumFinal;
                }
                String pathPortada = extraerPortada(tag, clave);
                cancionExtraida.setPathPortada(pathPortada);
                cancionExtraida.setPath(cancion.getAbsolutePath());
                
            }
 
            if (autores.isEmpty()) {
             	autores.add("Artista Desconocido");
            	cancionExtraida.setAutores(autores);
            }
            
             
			return cancionExtraida;
		}
		catch(Exception e) {
			System.err.println("No se pudo leer el archivo: " + cancion.getName() + " (" + e.getMessage() + ")");
			return null;
		}
		
		
		
	}
	
    public String extraerPortada(Tag tag, String claveAlbum){
    	
    	try {
    	Artwork artwork = tag.getFirstArtwork();
        if (artwork == null || artwork.getBinaryData() == null || artwork.getBinaryData().length == 0) {
            return "";
        }

        // Reemplaza caracteres prohibidos en rutas de Windows y Linux
        String pathSeguro = claveAlbum.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (pathSeguro.isEmpty()) {
            pathSeguro = "cover_default";
        }
        
        String extension;
        if ("png".equalsIgnoreCase(artwork.getMimeType())
                || (artwork.getMimeType() != null && artwork.getMimeType().contains("png"))) {
        	extension=".png";
        }
        else {
        	extension=".jpg";
        }
        
        Path rutaDestino = Paths.get(rutaCachePortadas, pathSeguro + extension);

        // Solo escribe el archivo si aún no está en caché
        if (Files.notExists(rutaDestino)) {
            Files.write(rutaDestino, artwork.getBinaryData());
        }

        return rutaDestino.toString();
  
    	}
    	catch (Exception e) {
    		return "";
    	}
    }
    
	
	private List<String> extraerAutores(Tag tag) {
        List<String> listaAutores = new ArrayList<>();
        List<String> artistasTag = tag.getAll(FieldKey.ARTIST);

        if (artistasTag != null) {
            for (String entrada : artistasTag) {
                if (entrada != null && !entrada.isBlank()) {
                    // Divide si vienen varios artistas en una sola etiqueta (ej. "Artist A; Artist B")
                    String[] autores = entrada.split("[;/]");
                    for (String autor : autores) {
                        String limpio = autor.trim();
                        if (!limpio.isEmpty() && !listaAutores.contains(limpio)) {
                            listaAutores.add(limpio);
                        }
                    }
                }
            }
        }
        return listaAutores;
    }
	
	
	
	private int extraerAnio(String anioTag) {
        if (anioTag == null || anioTag.isBlank()) {
            return 0;
        }
        try {
            // Muchos archivos traen "2023-08-15"; tomamos solo los primeros 4 dígitos
            String anio = anioTag.trim();
            if (anio.length() >= 4) {
                return Integer.parseInt(anio.substring(0, 4));
            }
            return Integer.parseInt(anio);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
	
	private String getNombreSinExtension(String nombreArchivo) {
        int ultimoPunto = nombreArchivo.lastIndexOf('.');
        if (ultimoPunto > 0) {
            return nombreArchivo.substring(0, ultimoPunto);
        }
        return nombreArchivo;
    }
}
