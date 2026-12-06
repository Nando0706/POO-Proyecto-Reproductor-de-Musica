package modelo;

import java.util.List;

import gestores.DAOBiblioteca;
import util.LectorMetadatos;

public class BibliotecaPrincipal {
	private DAOBiblioteca gestor;
	private LectorMetadatos lectorMetadatos;
	private List<String> rutas;
	private List<Album> albumenes;
	private List<Album>	playlists;
	
	public BibliotecaPrincipal() {
		// TODO Auto-generated constructor stub
	}

}
