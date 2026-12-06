package gestores;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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

public class DAOBiblioteca {
	private Path rutaBiblioteca;
	private final Path rutaPlaylist;
	private final Gson gson;
	
	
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
	
	public boolean existeCacheBiblioteca() {
		
		return Files.exists(rutaBiblioteca) && Files.isRegularFile(rutaBiblioteca);
	}
	
	public void crearCarpetas() {
		try {
		Files.createDirectories(rutaBiblioteca.getParent());
		Files.createDirectories(rutaPlaylist);
		}catch (IOException e) {
			System.err.println("Error al crear carpetas de biblioteca o playlist: " + e.getMessage());
		}
	}
	public List<Cancion> cargarBiblioteca() {
		if (existeCacheBiblioteca()) {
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
	public void guardarBiblioteca(List<Cancion> cancion) {
		try {
			Files.writeString(rutaBiblioteca, gson.toJson(cancion),StandardCharsets.UTF_8 );
		}catch (IOException e) {
			System.err.println("Error al guardar biblioteca.json: " + e.getMessage());
		}
	}
}
