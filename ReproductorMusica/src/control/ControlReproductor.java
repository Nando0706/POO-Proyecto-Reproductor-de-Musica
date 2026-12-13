package control;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import vista.VistaReproductorMain;

public class ControlReproductor implements ActionListener{
	private VistaReproductorMain vista;
	
	public ControlReproductor(VistaReproductorMain vista) {
		this.vista = vista;
		vista.getBtnTipoVista().addActionListener(this);
	}
	
	public void actionPerformed(ActionEvent e) {
		if(e.getSource() == vista.getBtnTipoVista()) {
			vista.getPanelCentral().show
		}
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
	
}
