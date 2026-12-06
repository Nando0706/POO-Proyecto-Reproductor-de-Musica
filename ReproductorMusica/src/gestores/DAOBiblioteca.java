package gestores;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DAOBiblioteca {
	private Path rutaBiblioteca;
	private final Path rutaPlaylist;
	
	
	
	public DAOBiblioteca(String rutaBase) {
		rutaBiblioteca=Paths.get(rutaBase,"biblioteca");
		rutaPlaylist=Paths.get(rutaBase,"playlist");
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
			System.err.println("Error al crear carpetas de biblioteca: " + e.getMessage());
		}
	}
	
}
