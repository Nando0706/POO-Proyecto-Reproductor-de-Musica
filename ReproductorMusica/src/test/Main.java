package test;

import java.awt.EventQueue;

import control.ControlBiblioteca;
import control.ControlPlaylist;
import control.ControlReproductor;
import dao.DAOBiblioteca;
import dao.DAOPlaylist;
import modelo.BibliotecaPrincipal;
import modelo.Cancion;
import modelo.Playlist;
import modelo.Reproductor;
import vista.VistaReproductorMain;

// Punto de inicio: crea el modelo, la vista y los controladores, y los conecta
public class Main {

	public static void main(String[] args) {
		// Swing pide que las ventanas se creen en su propio hilo
		EventQueue.invokeLater(new Runnable() {
			@Override
			public void run() {
				iniciar();
			}
		});
	}

	private static void iniciar() {
		// DAO
		DAOBiblioteca daoBiblioteca = new DAOBiblioteca();
		DAOPlaylist daoPlaylist = new DAOPlaylist();

		// Modelo, con los datos guardados
		Reproductor reproductor = new Reproductor();
		BibliotecaPrincipal biblioteca = new BibliotecaPrincipal();
		for (Cancion cancion : daoBiblioteca.cargar()) {
			biblioteca.agregarCancion(cancion);
		}
		for (Playlist playlist : daoPlaylist.cargar()) {
			biblioteca.agregarPlaylist(playlist);
		}

		// Vista
		VistaReproductorMain vista = new VistaReproductorMain();

		// Controladores
		new ControlReproductor(vista, reproductor);
		new ControlBiblioteca(vista, biblioteca, daoBiblioteca);
		new ControlPlaylist(vista, biblioteca, daoPlaylist);

		vista.mostrarListas(biblioteca);
		vista.setVisible(true);
	}
}
