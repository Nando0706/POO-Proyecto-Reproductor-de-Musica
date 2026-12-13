package gestores;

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
import modelo.ClienteListenBrainz;
import modelo.RegistroScrobble;

public class DAOActividad {
	private List<RegistroScrobble> historial;
	private ClienteListenBrainz clienteListenBrainz;
	private Path rutaHistorial;
	private Gson gson;
	
	
	public DAOActividad(String rutaBase) {
		rutaHistorial=Paths.get(rutaBase,"historial.json");
		gson = new GsonBuilder().setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) ->
                new JsonPrimitive(src.toString()))
        .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                LocalDate.parse(json.getAsString()))
        .create();;
		// TODO Auto-generated constructor stub
	}
	public boolean existeRuta() {
		return Files.exists(rutaHistorial) && Files.isRegularFile(rutaHistorial);
	}
	
	public void crearCarpeta()
	{
		try {
			Files.createDirectories(rutaHistorial.getParent());
		} catch (IOException e) {
			System.err.println("Error al crear carpeta" + e);
		}
	}
	
	public List<RegistroScrobble> cargarActividad() {
		if (!Files.exists(rutaHistorial)) {
			return new ArrayList<>();
		}
		try {
			String json = Files.readString(rutaHistorial);
			Type lista= new TypeToken<List<RegistroScrobble>>() {}.getType();
			List<RegistroScrobble> registros = gson.fromJson(json, lista);
			if (registros!=null) return registros;
			else return new ArrayList<>();
			
		}catch(Exception e){
			System.err.println("Error al cargar la actividad " + e);
			return new ArrayList<>();
		}
	}
	public void guardarActividad(List<RegistroScrobble> actividad) {
		try {
			Files.writeString(rutaHistorial,gson.toJson(actividad), StandardCharsets.UTF_8);
	
		} catch(IOException e) {
			System.err.println("Error al guardar el json de actividad " + e);
		}
	}
}
