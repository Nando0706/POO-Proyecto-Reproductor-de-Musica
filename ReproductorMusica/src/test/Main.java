
package test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import gestores.DAOBiblioteca;
import modelo.Album;
import modelo.BibliotecaPrincipal;
import modelo.Cancion;
import modelo.Playlist;
import util.LectorMetadatos;

public class Main {

	public static void main(String[] args) {
		String carpetaDatos = "data";
		String carpetaPortadas = Paths.get(carpetaDatos, "portadas").toString();

		DAOBiblioteca dao = new DAOBiblioteca(carpetaDatos);
		LectorMetadatos lector = new LectorMetadatos(carpetaPortadas);
		BibliotecaPrincipal biblioteca = new BibliotecaPrincipal(dao, lector);

	}
}
