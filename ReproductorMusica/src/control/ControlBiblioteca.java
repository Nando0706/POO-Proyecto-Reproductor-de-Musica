package control;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import dao.DAOBiblioteca;
import modelo.BibliotecaPrincipal;
import modelo.Cancion;
import modelo.Coleccion;
import util.LectorMetadatos;
import vista.VistaReproductorMain;

// Controla agregar carpetas, buscar y elegir qué lista se muestra
public class ControlBiblioteca implements ActionListener, ListSelectionListener {
	private VistaReproductorMain vista;
	private BibliotecaPrincipal biblioteca;
	private DAOBiblioteca dao;
	private LectorMetadatos lector;

	public ControlBiblioteca(VistaReproductorMain vista, BibliotecaPrincipal biblioteca, DAOBiblioteca dao) {
		this.vista = vista;
		this.biblioteca = biblioteca;
		this.dao = dao;
		this.lector = new LectorMetadatos();

		vista.getBtnAgregarCarpeta().addActionListener(this);
		vista.getBtnBuscar().addActionListener(this);
		vista.getCampoBusqueda().addActionListener(this); // tecla Enter
		vista.getListaColecciones().addListSelectionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == vista.getBtnAgregarCarpeta()) {
			agregarCarpeta();
		} else {
			buscar();
		}
	}

	// Se ejecuta al elegir la biblioteca, una playlist o un álbum en la lista izquierda
	@Override
	public void valueChanged(ListSelectionEvent e) {
		Coleccion seleccionada = vista.getColeccionSeleccionada();
		if (seleccionada != null) {
			vista.mostrarColeccion(seleccionada);
		}
	}

	private void agregarCarpeta() {
		File carpeta = vista.elegirCarpeta();
		if (carpeta == null) {
			return; // el usuario canceló
		}
		int agregadas = 0;
		for (Cancion cancion : lector.leerCarpeta(carpeta)) {
			if (biblioteca.agregarCancion(cancion)) {
				agregadas++;
			}
		}
		dao.guardar(biblioteca.getCanciones());
		vista.mostrarListas(biblioteca);
		vista.mostrarMensaje("Canciones agregadas: " + agregadas);
	}

	private void buscar() {
		Coleccion seleccionada = vista.getColeccionSeleccionada();
		if (seleccionada != null) {
			vista.mostrarCanciones(seleccionada.buscarCancion(vista.getCampoBusqueda().getText()));
		}
	}
}
