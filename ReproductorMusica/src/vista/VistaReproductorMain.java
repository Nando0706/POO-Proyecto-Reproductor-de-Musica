package vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Toolkit;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import org.eclipse.wb.swing.FocusTraversalOnArray;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.border.BevelBorder;
import java.awt.CardLayout;

public class VistaReproductorMain {

	private JFrame frmReproductorDeMsica;
	private JTextField campoBusqueda;
	private JPanel panelCuadriculaCanciones;
	private JButton btnBuscar;
	private JPanel panelCentral;
	private JButton btnTipoVista;

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					VistaReproductorMain window = new VistaReproductorMain();
					window.frmReproductorDeMsica.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public VistaReproductorMain() {
		inicializar();
	}
	
	public void agregarTarjetaCancion(String nombre, String autor, ImageIcon pathPortada) {
		JPanel tarjeta = new JPanel(new BorderLayout(0, 5));
		tarjeta.setPreferredSize(new Dimension(150, 195));
		tarjeta.setBackground(new Color(245, 247, 250));
		tarjeta.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(210, 215, 225)),
				new EmptyBorder(8, 8, 8, 8)));

		JLabel lblImagen = new JLabel();
		lblImagen.setHorizontalAlignment(SwingConstants.CENTER);
		lblImagen.setOpaque(true);
		lblImagen.setBackground(new Color(220, 228, 240));
		if (caratula != null) {
			lblImagen.setIcon(caratula);
		} else {
			lblImagen.setText("♪");
			lblImagen.setFont(new Font("Segoe UI", Font.BOLD, 36));
		}
		tarjeta.add(lblImagen, BorderLayout.CENTER);

		JPanel panelTexto = new JPanel();
		panelTexto.setLayout(new BoxLayout(panelTexto, BoxLayout.Y_AXIS));
		panelTexto.setOpaque(false);

		JLabel lblTitulo = new JLabel(titulo);
		JLabel lblArtista = new JLabel(artista);
		lblArtista.setForeground(Color.DARK_GRAY);

		panelTexto.add(lblTitulo);
		panelTexto.add(lblArtista);
		tarjeta.add(panelTexto, BorderLayout.SOUTH);

		panelCuadriculaCanciones.add(tarjeta);
	}
	

	private void inicializar() {
		frmReproductorDeMsica = new JFrame();
		frmReproductorDeMsica.setIconImage(Toolkit.getDefaultToolkit().getImage(VistaReproductorMain.class.getResource("/imagenes/main.png")));
		frmReproductorDeMsica.setTitle("Reproductor de Música");
		frmReproductorDeMsica.setBounds(new Rectangle(100, 100, 1050, 650));
		frmReproductorDeMsica.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmReproductorDeMsica.getContentPane().setLayout(new BorderLayout(0, 0));

		//MENU BAR
		JMenuBar menuBar = new JMenuBar();
		frmReproductorDeMsica.setJMenuBar(menuBar);

		JMenu menuArchivo = new JMenu("Archivo");
		menuBar.add(menuArchivo);

		JMenuItem abrirArchivo = new JMenuItem("Abrir archivo");
		menuArchivo.add(abrirArchivo);

		JMenuItem abrirCarpeta = new JMenuItem("Abrir carpeta");
		menuArchivo.add(abrirCarpeta);

		JSeparator separator = new JSeparator();
		menuArchivo.add(separator);

		JMenuItem nuevaLista = new JMenuItem("Nueva lista de reproducción");
		menuArchivo.add(nuevaLista);

		JMenuItem guardarLista = new JMenuItem("Guardar lista de reproducción");
		menuArchivo.add(guardarLista);

		JSeparator separatorArchivoSalir = new JSeparator();
		menuArchivo.add(separatorArchivoSalir);

		JMenuItem salir = new JMenuItem("Salir");
		menuArchivo.add(salir);

		JMenu menuReproduccion = new JMenu("Reproducción");
		menuBar.add(menuReproduccion);

		JMenuItem reproducirPausa = new JMenuItem("Reproducir / Pausar");
		menuReproduccion.add(reproducirPausa);

		JMenuItem detener = new JMenuItem("Detener");
		menuReproduccion.add(detener);

		JMenuItem anterior = new JMenuItem("Anterior");
		menuReproduccion.add(anterior);

		JMenuItem siguiente = new JMenuItem("Siguiente");
		menuReproduccion.add(siguiente);

		JSeparator separadorMenuReproduccion = new JSeparator();
		menuReproduccion.add(separadorMenuReproduccion);

		JCheckBoxMenuItem aleatorio = new JCheckBoxMenuItem("Aleatorio");
		menuReproduccion.add(aleatorio);

		JCheckBoxMenuItem repetir = new JCheckBoxMenuItem("Repetir");
		menuReproduccion.add(repetir);

		JMenu menuBuscar = new JMenu("Buscar");
		menuBar.add(menuBuscar);

		JMenuItem buscarBiblioteca = new JMenuItem("Buscar en biblioteca");
		menuBuscar.add(buscarBiblioteca);

		JMenuItem mostrarOcultarCola = new JMenuItem("Mostrar/Ocultar cola de reproducción");
		menuBuscar.add(mostrarOcultarCola);

		JMenu ordenarPor = new JMenu("Ordenar por");
		menuBuscar.add(ordenarPor);

		JMenuItem ordenarTitulo = new JMenuItem("Título");
		ordenarPor.add(ordenarTitulo);

		JMenuItem ordenarArtista = new JMenuItem("Artista");
		ordenarPor.add(ordenarArtista);

		JMenuItem ordenarAlbum = new JMenuItem("Álbum");
		ordenarPor.add(ordenarAlbum);

		JMenuItem ordenarDuracion = new JMenuItem("Duración");
		ordenarPor.add(ordenarDuracion);

		JMenu menuAyuda = new JMenu("Ayuda");
		menuBar.add(menuAyuda);

		JMenuItem acercaDe = new JMenuItem("Acerca de");
		menuAyuda.add(acercaDe);
		// FIN MENU BAR
		
		
		
		// PANEL  SUPERIOR
		JPanel panelSuperior = new JPanel();
		frmReproductorDeMsica.getContentPane().add(panelSuperior, BorderLayout.NORTH);
		panelSuperior.setLayout(new BorderLayout(0, 0));
	
		
		// Panel NAVEGACION
		JPanel panelNav = new JPanel();
		panelNav.setPreferredSize(new Dimension(220, 35));
		panelSuperior.add(panelNav, BorderLayout.WEST);
		panelNav.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

		JButton btnAtras = new JButton("");
		btnAtras.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/go-previous.png")));
		panelNav.add(btnAtras);

		JButton btnAdelante = new JButton("");
		btnAdelante.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/go-next.png")));
		panelNav.add(btnAdelante);
		
		JButton btnFuente = new JButton("Fuente: Local");
		panelNav.add(btnFuente);
		//
		
		// Panel SELECCION
		JPanel panelSeleccion = new JPanel();
		panelSuperior.add(panelSeleccion, BorderLayout.CENTER);
		panelSeleccion.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

		JButton btnActReciente = new JButton("Actividad Reciente");
		panelSeleccion.add(btnActReciente);
		
		JButton btnAlbum = new JButton("Álbum");
		panelSeleccion.add(btnAlbum);

		JButton btnMusica = new JButton("Música");
		panelSeleccion.add(btnMusica);

		JButton btnArtistas = new JButton("Artistas");
		panelSeleccion.add(btnArtistas);
		
		JSeparator Separador = new JSeparator();
		Separador.setPreferredSize(new Dimension(2, 24));
		Separador.setOrientation(SwingConstants.VERTICAL);
		panelSeleccion.add(Separador);
		
		btnTipoVista = new JButton("Vistas: Cuadricula");
		panelSeleccion.add(btnTipoVista);
		//
		
		// Panel BUSCAR
		JPanel panelBuscar = new JPanel();
		panelBuscar.setPreferredSize(new Dimension(250, 35));
		panelSuperior.add(panelBuscar, BorderLayout.EAST);
		panelBuscar.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 5));

		campoBusqueda = new JTextField();
		panelBuscar.add(campoBusqueda);
		campoBusqueda.setColumns(16);

		btnBuscar = new JButton("Buscar");
		panelBuscar.add(btnBuscar);
		//
		//
		
		
		
		// PANEL IZQUIERDO (ARBOL DE BUSQUEDA)
		JScrollPane scrollIzquierdo = new JScrollPane();
		scrollIzquierdo.setBackground(Color.WHITE);
		scrollIzquierdo.setForeground(Color.GRAY);
		scrollIzquierdo.setPreferredSize(new Dimension(180, 0));
		frmReproductorDeMsica.getContentPane().add(scrollIzquierdo, BorderLayout.WEST);

		// Arbol BUSQUEDA
		JTree treeBiblioteca = new JTree();
		treeBiblioteca.setBorder(new EmptyBorder(5, 10, 10, 10));
		treeBiblioteca.setForeground(Color.WHITE);
		treeBiblioteca.setModel(new DefaultTreeModel(
			new DefaultMutableTreeNode("Canciones") {
				{
					DefaultMutableTreeNode node_1;
					node_1 = new DefaultMutableTreeNode("Rock");
					node_1.add(new DefaultMutableTreeNode("blue"));
					node_1.add(new DefaultMutableTreeNode("violet"));
					node_1.add(new DefaultMutableTreeNode("red"));
					node_1.add(new DefaultMutableTreeNode("yellow"));
					add(node_1);
					node_1 = new DefaultMutableTreeNode("Pop");
					node_1.add(new DefaultMutableTreeNode("basketball"));
					node_1.add(new DefaultMutableTreeNode("soccer"));
					node_1.add(new DefaultMutableTreeNode("football"));
					node_1.add(new DefaultMutableTreeNode("hockey"));
					add(node_1);
					node_1 = new DefaultMutableTreeNode("Indie");
					node_1.add(new DefaultMutableTreeNode("hot dogs"));
					node_1.add(new DefaultMutableTreeNode("pizza"));
					node_1.add(new DefaultMutableTreeNode("ravioli"));
					node_1.add(new DefaultMutableTreeNode("bananas"));
					add(node_1);
				}
			}
		));
		scrollIzquierdo.setViewportView(treeBiblioteca);
		//
		//
		
		
		
		// PANEL CENTRAL (VISTA MULTIMEDIA)
		panelCentral = new JPanel();
		frmReproductorDeMsica.getContentPane().add(panelCentral, BorderLayout.CENTER);
		panelCentral.setLayout(new CardLayout(0, 0));
		JScrollPane scrollPaneLista = new JScrollPane();
		JScrollPane scrollPaneCuadricula = new JScrollPane();
		panelCentral.add(scrollPaneLista);
		panelCentral.add(scrollPaneCuadricula, "Niggas");
		
		// LISTA MULTIMEDIA
		JTable tablaCanciones = new JTable();
		tablaCanciones.setEnabled(false);
		tablaCanciones.setVisible(false);
		tablaCanciones.setRowSelectionAllowed(false);
		tablaCanciones.setModel(new DefaultTableModel(
			new Object[][] {},
			new String[] { "Álbum", "#", "Título", "Duración", "Calificación", "Artista" }
		));
		scrollPaneLista.setViewportView(tablaCanciones);
		//
		
		
		// CUADRICULA MULTIMEDIA
		panelCuadriculaCanciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 18));
		panelCuadriculaCanciones.setBackground(Color.WHITE);
		scrollPaneCuadricula.setViewportView(panelCuadriculaCanciones);
		
		// FIN PANEL CENTRAL (VISTA MULTIMEDIA)
		
		
		
		// PANEL DERECHO
		JScrollPane scrollDerecho = new JScrollPane();
		scrollDerecho.setPreferredSize(new Dimension(250, 0));
		frmReproductorDeMsica.getContentPane().add(scrollDerecho, BorderLayout.EAST);
		
		
		// Panel COLA
		JPanel panelCola = new JPanel();
		scrollDerecho.setViewportView(panelCola);
		panelCola.setLayout(new BorderLayout(0, 0));

		// Panel INFO_REPRODUCCION
		JPanel panelInfoActual = new JPanel();
		panelCola.add(panelInfoActual, BorderLayout.NORTH);
		panelInfoActual.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));

		JLabel lblCaratulaMini = new JLabel("");
		panelInfoActual.add(lblCaratulaMini);

		JLabel lblInfoPista = new JLabel("Sin reproducción");
		panelInfoActual.add(lblInfoPista);
		//
		
		// Panel COLA_REPRODUCCION
		JList<String> listaCola = new JList<>();
		panelCola.add(listaCola, BorderLayout.CENTER);
		//
		//FIN Panel COLA
		
		//FIN PANEL DERECHO
		
		
		
		// PANEL CONTROLES
		JPanel panelControles = new JPanel();
		panelControles.setPreferredSize(new Dimension(0, 100));
		frmReproductorDeMsica.getContentPane().add(panelControles, BorderLayout.SOUTH);
		panelControles.setLayout(new BorderLayout(0, 0));

		// Panel BARRA_ESTADO_CANCION
		JPanel panelEstadoCancion = new JPanel();
		panelEstadoCancion.setBorder(new EmptyBorder(3, 20, 0, 20));
		panelControles.add(panelEstadoCancion, BorderLayout.NORTH);
		panelEstadoCancion.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

		JLabel lblTiempo = new JLabel("00:00");
		lblTiempo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTiempo.setPreferredSize(new Dimension(45, 14));
		panelEstadoCancion.add(lblTiempo);

		JSlider sliderProgreso = new JSlider();
		sliderProgreso.setValue(0);
		sliderProgreso.setPreferredSize(new Dimension(850, 26));
		panelEstadoCancion.add(sliderProgreso);
		//
		
		
		// Bloque RELLENO_WEST
		JPanel panelIzquierdoControles = new JPanel();
		panelIzquierdoControles.setPreferredSize(new Dimension(245, 0));
		panelControles.add(panelIzquierdoControles, BorderLayout.WEST);
		//
		
		// Botones CENTRALES
		JPanel panelBotones = new JPanel();
		panelControles.add(panelBotones, BorderLayout.CENTER);
		panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));

		JButton btnRepetir = new JButton("");
		btnRepetir.setBorder(null);
		btnRepetir.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/control_repeat_blue.png")));
		panelBotones.add(btnRepetir);

		JButton btnDetener = new JButton("");
		btnDetener.setBorder(null);
		btnDetener.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/Stop.png")));
		panelBotones.add(btnDetener);

		JButton btnAnterior = new JButton("");
		btnAnterior.setBorder(null);
		
		btnAnterior.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/Previous1.png")));
		panelBotones.add(btnAnterior);

		JButton btnPlay = new JButton("");
		btnPlay.setBorder(null);
		btnPlay.setIconTextGap(8);
		btnPlay.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/Play.png")));
		panelBotones.add(btnPlay);

		JButton btnSiguiente = new JButton("");
		btnSiguiente.setBorder(null);
		btnSiguiente.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/Next.png")));
		panelBotones.add(btnSiguiente);

		JButton btnAleatorio = new JButton("");
		btnAleatorio.setBorder(null);
		btnAleatorio.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/button-shuffle (1).png")));
		panelBotones.add(btnAleatorio);
		
		JLabel lblVolumen = new JLabel("");
		lblVolumen.setIcon(new ImageIcon(VistaReproductorMain.class.getResource("/imagenes/speaker.png")));
		lblVolumen.setBorder(new EmptyBorder(0, 0, 0, 10));
		panelBotones.add(lblVolumen);

		JSlider sliderVolumen = new JSlider();
		sliderVolumen.setPreferredSize(new Dimension(100, 26));
		panelBotones.add(sliderVolumen);
		//
		//FIN PANEL CONTROLES
		
		//Bloque RELLENO_EAST
		JPanel panelDerecho = new JPanel();
		panelDerecho.setPreferredSize(new Dimension(150, 10));
		panelControles.add(panelDerecho, BorderLayout.EAST);
		frmReproductorDeMsica.setFocusTraversalPolicy(new FocusTraversalOnArray(new Component[]{frmReproductorDeMsica.getContentPane(), panelSuperior, panelNav, btnAtras, btnAdelante, panelBuscar, campoBusqueda, btnBuscar, scrollIzquierdo, treeBiblioteca, scrollDerecho, panelCola, panelInfoActual, listaCola, lblCaratulaMini, lblInfoPista, panelControles, sliderProgreso, lblTiempo, panelBotones, btnAnterior, panelSeleccion, btnMusica, btnAlbum, btnArtistas, panelEstadoCancion, lblVolumen, Separador, scrollPaneLista, scrollPaneCuadricula}));
	}
	
	public JButton getBtnTipoVista() {
		return btnTipoVista;
	}
	
	public JPanel getPanelCentral() {
		return panelCentral;
	}
	
	
}