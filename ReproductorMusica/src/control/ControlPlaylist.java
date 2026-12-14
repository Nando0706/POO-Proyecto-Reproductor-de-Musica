package control;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import dao.DAOPlaylist;
import modelo.BibliotecaPrincipal;
import modelo.Cancion;
import modelo.Coleccion;
import modelo.Playlist;
import vista.VistaReproductorMain;

// Controla crear y eliminar playlists, y agregar o quitar sus canciones

public class ControlPlaylist implements ActionListener {
	private VistaReproductorMain vista;
	private BibliotecaPrincipal biblioteca;
	private DAOPlaylist dao;

	public ControlPlaylist(VistaReproductorMain vista, BibliotecaPrincipal biblioteca, DAOPlaylist dao) {
		this.vista = vista;
		this.biblioteca = biblioteca;
		this.dao = dao;

		vista.getBtnNuevaPlaylist().addActionListener(this);
		vista.getBtnEliminarPlaylist().addActionListener(this);
		vista.getBtnAgregarAPlaylist().addActionListener(this);
		vista.getBtnQuitarDePlaylist().addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == vista.getBtnNuevaPlaylist()) {
			crearPlaylist();
		} else if (e.getSource() == vista.getBtnEliminarPlaylist()) {
			eliminarPlaylist();
		} else if (e.getSource() == vista.getBtnAgregarAPlaylist()) {
			agregarCancion();
		} else if (e.getSource() == vista.getBtnQuitarDePlaylist()) {
			quitarCancion();
		}
	}

	private void crearPlaylist() {
		String nombre = vista.pedirTexto("Nombre de la playlist:");
		if (nombre == null || nombre.isBlank()) {
			return;
		}
		if (biblioteca.agregarPlaylist(new Playlist(nombre.trim()))) {
			dao.guardar(biblioteca.getPlaylists());
			vista.mostrarListas(biblioteca);
		} else {
			vista.mostrarMensaje("Ya existe una playlist con ese nombre");
		}
	}

	private void eliminarPlaylist() {
		Playlist playlist = obtenerPlaylistSeleccionada();
		if (playlist != null && vista.confirmar("¿Eliminar la playlist " + playlist.getNombre() + "?")) {
			biblioteca.eliminarPlaylist(playlist);
			dao.guardar(biblioteca.getPlaylists());
			vista.mostrarListas(biblioteca);
		}
	}

	private void agregarCancion() {
		Cancion cancion = vista.getCancionSeleccionada();
		if (cancion == null) {
			vista.mostrarMensaje("Primero selecciona una canción de la tabla");
			return;
		}
		if (biblioteca.getPlaylists().isEmpty()) {
			vista.mostrarMensaje("Primero crea una playlist");
			return;
		}
		Playlist playlist = vista.elegirPlaylist(biblioteca.getPlaylists());
		if (playlist == null) {
			return; // el usuario canceló
		}
		if (playlist.agregarCancion(cancion)) {
			dao.guardar(biblioteca.getPlaylists());
			vista.getListaColecciones().repaint(); // actualiza el número de canciones
		} else {
			vista.mostrarMensaje("La canción ya está en esa playlist");
		}
	}

	private void quitarCancion() {
		Playlist playlist = obtenerPlaylistSeleccionada();
		if (playlist == null) {
			return;
		}
		Cancion cancion = vista.getCancionSeleccionada();
		if (cancion == null) {
			vista.mostrarMensaje("Primero selecciona una canción de la tabla");
			return;
		}
		playlist.eliminarCancion(cancion);
		dao.guardar(biblioteca.getPlaylists());
		vista.mostrarColeccion(playlist);
		vista.getListaColecciones().repaint();
	}

	// La lista izquierda también contiene la biblioteca y los álbumes, que no son playlists
	
	private Playlist obtenerPlaylistSeleccionada() {
		Coleccion seleccionada = vista.getColeccionSeleccionada();
		if (seleccionada instanceof Playlist) {
			return (Playlist) seleccionada;
		}
		vista.mostrarMensaje("Primero selecciona una playlist de la izquierda");
		return null;
	}
}
