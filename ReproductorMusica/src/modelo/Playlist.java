package modelo;

// Lista de canciones creada por el usuario
public class Playlist extends Coleccion {

	public Playlist(String nombre) {
		super(nombre);
	}

	@Override
	public String getTitulo() {
		return nombre + " (" + canciones.size() + ")";
	}
}
