package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import modelo.Album;
import modelo.BibliotecaPrincipal;
import modelo.Cancion;
import modelo.Coleccion;
import modelo.Playlist;

// Solo dibuja la ventana y muestra datos. Las decisiones las toman los controladores
public class VistaReproductorMain extends JFrame {
	private static final long serialVersionUID = 1L;

	private JButton btnAgregarCarpeta;
	private JButton btnNuevaPlaylist;
	private JButton btnEliminarPlaylist;
	private JButton btnAgregarAPlaylist;
	private JButton btnQuitarDePlaylist;
	private JTextField campoBusqueda;
	private JButton btnBuscar;

	private DefaultListModel<Coleccion> modeloLista;
	private JList<Coleccion> listaColecciones;
	private DefaultTableModel modeloTabla;
	private JTable tablaCanciones;
	private List<Cancion> cancionesMostradas; // mismas canciones y orden que la tabla

	private JLabel lblCancionActual;
	private JLabel lblTiempo;
	private JProgressBar barraProgreso;
	private JButton btnAnterior;
	private JButton btnPlay;
	private JButton btnSiguiente;
	private JButton btnRetroceder;
	private JButton btnAdelantar;
	private ImageIcon iconoPlay;
	private ImageIcon iconoPausa;

	public VistaReproductorMain() {
		cancionesMostradas = new ArrayList<>();

		setTitle("Reproductor de Música");
		setIconImage(cargarIcono("main.png").getImage());
		setBounds(100, 100, 1050, 650);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		crearPanelSuperior();
		crearListaIzquierda();
		crearTabla();
		crearPanelControles();
	}

	//Construccion Panel superior
	
	private void crearPanelSuperior() {
		JPanel panelSuperior = new JPanel(new BorderLayout());
		getContentPane().add(panelSuperior, BorderLayout.NORTH);
		
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		panelSuperior.add(panelBotones, BorderLayout.WEST);

		btnAgregarCarpeta = new JButton("Agregar carpeta");
		panelBotones.add(btnAgregarCarpeta);
		btnNuevaPlaylist = new JButton("Nueva playlist");
		panelBotones.add(btnNuevaPlaylist);
		btnEliminarPlaylist = new JButton("Eliminar playlist");
		panelBotones.add(btnEliminarPlaylist);
		btnAgregarAPlaylist = new JButton("Agregar a playlist");
		panelBotones.add(btnAgregarAPlaylist);
		btnQuitarDePlaylist = new JButton("Quitar de playlist");
		panelBotones.add(btnQuitarDePlaylist);

		JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelSuperior.add(panelBuscar, BorderLayout.EAST);

		campoBusqueda = new JTextField(14);
		panelBuscar.add(campoBusqueda);
		btnBuscar = new JButton("Buscar");
		panelBuscar.add(btnBuscar);
	}

	
	
	//Crear panel izquierdo
	
	private void crearListaIzquierda() {
		modeloLista = new DefaultListModel<>();
		listaColecciones = new JList<>(modeloLista);
		listaColecciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		JScrollPane scrollCarpetas = new JScrollPane(listaColecciones);
		scrollCarpetas.setPreferredSize(new Dimension(200, 0));
		getContentPane().add(scrollCarpetas, BorderLayout.WEST);
	}

	//Crear panel central
	
	private void crearTabla() {
		String[] columnas = { "Título", "Artista", "Álbum", "Duración" };
		modeloTabla = new DefaultTableModel(columnas, 0);
		tablaCanciones = new JTable(modeloTabla);
		tablaCanciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCanciones.setDefaultEditor(Object.class, null); // no se puede escribir en las celdas
		getContentPane().add(new JScrollPane(tablaCanciones), BorderLayout.CENTER);
	}

	
	
	//Crear panel inferior
	
	private void crearPanelControles() {
		JPanel panelControles = new JPanel(new BorderLayout(10, 5));
		panelControles.setBorder(new EmptyBorder(8, 20, 8, 20));
		getContentPane().add(panelControles, BorderLayout.SOUTH);

		lblCancionActual = new JLabel("Sin reproducción", SwingConstants.CENTER);
		panelControles.add(lblCancionActual, BorderLayout.NORTH);

		barraProgreso = new JProgressBar();
		panelControles.add(barraProgreso, BorderLayout.CENTER);
		lblTiempo = new JLabel("0:00 / 0:00");
		lblTiempo.setPreferredSize(new Dimension(90, 20));
		panelControles.add(lblTiempo, BorderLayout.EAST);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
		panelControles.add(panelBotones, BorderLayout.SOUTH);

		iconoPlay = cargarIcono("Play.png");
		iconoPausa = cargarIcono("Pause.png");
		btnAnterior = new JButton(cargarIcono("Previous1.png"));
		panelBotones.add(btnAnterior);
		btnRetroceder = new JButton("-15 s");
		panelBotones.add(btnRetroceder);
		btnPlay = new JButton(iconoPlay);
		panelBotones.add(btnPlay);
		btnAdelantar = new JButton("+15 s");
		panelBotones.add(btnAdelantar);
		btnSiguiente = new JButton(cargarIcono("Next.png"));
		panelBotones.add(btnSiguiente);
	}

	private ImageIcon cargarIcono(String nombre) {
		return new ImageIcon(getClass().getResource("/imagenes/" + nombre));
	}

	

	//Llena la lista izquierda: la biblioteca, las playlists y los álbumes
	
	public void mostrarListas(BibliotecaPrincipal biblioteca) {
		modeloLista.clear();
		modeloLista.addElement(biblioteca);
		for (Playlist playlist : biblioteca.getPlaylists()) {
			modeloLista.addElement(playlist);
		}
		for (Album album : biblioteca.getAlbumes()) {
			modeloLista.addElement(album);
		}
		listaColecciones.setSelectedIndex(0);
	}
	
	//Muestra canciones al vaciar la barra de busqueda
	
	public void mostrarColeccion(Coleccion coleccion) {
		campoBusqueda.setText("");
		mostrarCanciones(coleccion.getCanciones());
	}
	
	
	//Muestra canciones de playlist y albumes
	
	public void mostrarCanciones(List<Cancion> canciones) {
		cancionesMostradas = new ArrayList<>(canciones);
		modeloTabla.setRowCount(0); //borra las filas anteriores
		for (Cancion cancion : canciones) {
			Object[] fila = { cancion.getNombre(), cancion.getArtista(), cancion.getAlbum(),
					formatearTiempo(cancion.getDuracion()) };
			modeloTabla.addRow(fila);
		}
	}

	
	//Muestra la cancion con reproduccion actual
	
	public void mostrarCancionActual(Cancion cancion, int segundos) {
		lblCancionActual.setText(cancion.getNombre() + " - " + cancion.getArtista());
		lblTiempo.setText(formatearTiempo(segundos) + " / " + formatearTiempo(cancion.getDuracion()));
		barraProgreso.setMaximum(cancion.getDuracion());
		barraProgreso.setValue(segundos);
	}

	//Muestra estado del icono de la cancion
	
	public void mostrarEstado(boolean sonando) {
		if (sonando) {
			btnPlay.setIcon(iconoPausa);
		} else {
			btnPlay.setIcon(iconoPlay);
		}
	}

	// Convierte segundos en minutos formato (0:00).
	
	private String formatearTiempo(int segundos) {
		return String.format("%d:%02d", segundos / 60, segundos % 60);
	}

	
	//Ventanas para preguntar o avisar 

	public void mostrarMensaje(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje);
	}

	public String pedirTexto(String mensaje) {
		return JOptionPane.showInputDialog(this, mensaje);
	}

	public boolean confirmar(String mensaje) {
		int respuesta = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION);
		return respuesta == JOptionPane.YES_OPTION;
	}

	// Devuelve null si el usuario cancela
	
	public File elegirCarpeta() {
		JFileChooser selector = new JFileChooser();
		selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
			return selector.getSelectedFile();
		}
		return null;
	}

	// Devuelve null si el usuario cancela
	
	public Playlist elegirPlaylist(List<Playlist> playlists) {
		return (Playlist) JOptionPane.showInputDialog(this, "Elige la playlist:", "Agregar a playlist",
				JOptionPane.QUESTION_MESSAGE, null, playlists.toArray(), playlists.get(0));
	}

	
	//Seleccion de usuario
	
	public Coleccion getColeccionSeleccionada() {
		return listaColecciones.getSelectedValue();
	}

	// Devuelve null si no hay ninguna fila seleccionada
	
	public Cancion getCancionSeleccionada() {
		int fila = tablaCanciones.getSelectedRow();
		if (fila == -1) {
			return null;
		}
		return cancionesMostradas.get(fila);
	}

	public List<Cancion> getCancionesMostradas() {
		return cancionesMostradas;
	}

	// Getters

	public JButton getBtnAgregarCarpeta() {
		return btnAgregarCarpeta;
	}

	public JButton getBtnNuevaPlaylist() {
		return btnNuevaPlaylist;
	}

	public JButton getBtnEliminarPlaylist() {
		return btnEliminarPlaylist;
	}

	public JButton getBtnAgregarAPlaylist() {
		return btnAgregarAPlaylist;
	}

	public JButton getBtnQuitarDePlaylist() {
		return btnQuitarDePlaylist;
	}

	public JTextField getCampoBusqueda() {
		return campoBusqueda;
	}

	public JButton getBtnBuscar() {
		return btnBuscar;
	}

	public JList<Coleccion> getListaColecciones() {
		return listaColecciones;
	}

	public JTable getTablaCanciones() {
		return tablaCanciones;
	}

	public JButton getBtnAnterior() {
		return btnAnterior;
	}

	public JButton getBtnPlay() {
		return btnPlay;
	}

	public JButton getBtnRetroceder() {
		return btnRetroceder;
	}

	public JButton getBtnAdelantar() {
		return btnAdelantar;
	}

	public JButton getBtnSiguiente() {
		return btnSiguiente;
	}
}
