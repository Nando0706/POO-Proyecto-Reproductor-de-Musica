package dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

import modelo.Cancion;

// DAO: solo guarda y carga las canciones en data/biblioteca.json
public class DAOBiblioteca {
	private Path archivo = Paths.get("data", "biblioteca.json");
	private Gson gson = new Gson(); // convierte objetos a JSON y JSON a objetos

	public List<Cancion> cargar() {
		List<Cancion> canciones = new ArrayList<>();
		if (!Files.exists(archivo)) {
			return canciones; // la primera vez todavía no hay archivo
		}
		try {
			String json = Files.readString(archivo);
			for (Cancion cancion : gson.fromJson(json, Cancion[].class)) {
				canciones.add(cancion);
			}
		} catch (Exception e) {
			System.err.println("Error al cargar la biblioteca: " + e.getMessage());
		}
		return canciones;
	}

	public void guardar(List<Cancion> canciones) {
		try {
			Files.createDirectories(archivo.getParent());
			Files.writeString(archivo, gson.toJson(canciones));
		} catch (IOException e) {
			System.err.println("Error al guardar la biblioteca: " + e.getMessage());
		}
	}
}
