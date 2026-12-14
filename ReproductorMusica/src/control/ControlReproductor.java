package control;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Timer;

import modelo.Cancion;
import modelo.Reproductor;
import vista.VistaReproductorMain;

// Controla play/pausa, siguiente, anterior, adelantar y retroceder

public class ControlReproductor implements ActionListener {
	private static final int SALTO_SEGUNDOS = 15;

	private VistaReproductorMain vista;
	private Reproductor reproductor;
	private Timer reloj; // avisa cada medio segundo

	public ControlReproductor(VistaReproductorMain vista, Reproductor reproductor) {
		this.vista = vista;
		this.reproductor = reproductor;

		vista.getBtnPlay().addActionListener(this);
		vista.getBtnSiguiente().addActionListener(this);
		vista.getBtnAnterior().addActionListener(this);
		vista.getBtnAdelantar().addActionListener(this);
		vista.getBtnRetroceder().addActionListener(this);

		// Doble clic en una canción de la tabla
		
		vista.getTablaCanciones().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					reproducirSeleccionada();
				}
			}
		});

		reloj = new Timer(500, this);
		reloj.start();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == reloj) {
			revisarCancion();
		} else if (e.getSource() == vista.getBtnPlay()) {
			if (reproductor.hayCancionCargada()) {
				reproductor.pausarOContinuar();
			} else {
				reproducirSeleccionada();
			}
		} else if (e.getSource() == vista.getBtnSiguiente()) {
			reproductor.siguiente();
		} else if (e.getSource() == vista.getBtnAnterior()) {
			reproductor.anterior();
		} else if (e.getSource() == vista.getBtnAdelantar()) {
			reproductor.saltar(SALTO_SEGUNDOS);
		} else if (e.getSource() == vista.getBtnRetroceder()) {
			reproductor.saltar(-SALTO_SEGUNDOS);
		}
		actualizarVista();
	}

	// La lista que se ve en la tabla se convierte en la cola de reproducción
	
	private void reproducirSeleccionada() {
		if (vista.getCancionesMostradas().isEmpty()) {
			return;
		}
		int fila = vista.getTablaCanciones().getSelectedRow();
		if (fila == -1) {
			fila = 0; // no hay ninguna seleccionada: empieza por la primera
		}
		reproductor.reproducir(vista.getCancionesMostradas(), fila);
		actualizarVista();
	}

	// Pasa a la siguiente cuando termina una canción, o avisa si falló
	
	private void revisarCancion() {
		if (reproductor.cancionTerminada()) {
			reproductor.siguiente();
		} else if (reproductor.huboFallo()) {
			reproductor.detener();
			vista.mostrarMensaje("No se pudo reproducir: " + reproductor.getCancionActual().getNombre());
		}
	}

	private void actualizarVista() {
		vista.mostrarEstado(reproductor.estaSonando());
		Cancion actual = reproductor.getCancionActual();
		if (actual != null) {
			vista.mostrarCancionActual(actual, reproductor.getSegundos());
		}
	}
}
