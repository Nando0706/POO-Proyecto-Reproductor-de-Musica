package gestores;

import java.io.File;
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

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import modelo.Cancion;

// DAO: Guarda y carga objetos del disco
//Este archuvi guarda y carga la lista de canciones en un archivo JSON
public class DAOBiblioteca {
	private Path rutaBiblioteca;
	private final Path rutaPlaylist;
	private final Gson gson;
	
	//Recibe una carpeta base y define dos rutas dentro de ella
		// archivo biblioteca (donde se guardan las canciones)
		//Playlist
	public DAOBiblioteca(String rutaBase) {
		
		rutaBiblioteca=Paths.get(rutaBase,"biblioteca");
		rutaPlaylist=Paths.get(rutaBase,"playlist");
		gson= new GsonBuilder().setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                        new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                        LocalDate.parse(json.getAsString()))
                .create();;
		// TODO Auto-generated constructor stub
	}
	
	//Revisa si el archivo de la biblioteca ya existe
	public boolean existeCacheBiblioteca() {
		
		return Files.exists(rutaBiblioteca) && Files.isRegularFile(rutaBiblioteca);
	}
	
	// Crea las carpetas necesarias si no existe
	public void crearCarpetas() {
		try {
		Files.createDirectories(rutaBiblioteca.getParent());
		Files.createDirectories(rutaPlaylist);
		}catch (IOException e) {
			System.err.println("Error al crear carpetas de biblioteca o playlist: " + e.getMessage());
		}
	}
	
	
	//Lee el archivo JSON y lo convierte en una LIst<Cancion>
	//Si no existe o falla devuelve una lista vacia
	public List<Cancion> cargarBiblioteca() {
		if (!existeCacheBiblioteca()) {
			return new ArrayList<>();
		}
		try {
			String json = Files.readString(rutaBiblioteca, StandardCharsets.UTF_8);
			Type lista= new TypeToken<List<Cancion>>() {}.getType();
			List<Cancion> canciones = gson.fromJson(json, lista);
			if (canciones!=null) {
				return canciones;
			}
			else {
				return new ArrayList<>();
			}
			
		}catch(Exception e) {
			System.err.println("Error al cargar biblioteca.json: " + e.getMessage());
            return new ArrayList<>();
		}
	}
	
	//Convierte la lista de canciones a JSON y la escribe en el archivo 
	public void guardarBiblioteca(List<Cancion> cancion) {
		try {	
			Files.createDirectories(rutaBiblioteca.getParent());
			//Todo se escribe en json.temp
			Path temp = rutaBiblioteca.resolveSibling("biblioteca.json.tmp");
			//Solo si la escritura termina bien, el archivo temporal remplaza al biblioteca.json real7
			// Evita daniar el archivo orignial si se cierra el programa repentinamente
			Files.writeString(temp, gson.toJson(cancion), StandardCharsets.UTF_8);
			Files.move(temp, rutaBiblioteca, StandardCopyOption.REPLACE_EXISTING);
			
			//Files.writeString(rutaBiblioteca, gson.toJson(cancion),StandardCharsets.UTF_8 );
		}catch (IOException e) {
			System.err.println("Error al guardar biblioteca.json: " + e.getMessage());
		}
	}
}
