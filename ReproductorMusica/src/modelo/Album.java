package modelo;

// Canciones que tienen el mismo nombre de álbum. Se arma solo, no lo crea el usuario
public class Album extends Coleccion {

	public Album(String nombre) {
		super(nombre);
	}

	@Override
	public String getTitulo() {
		return "Álbum: " + nombre + " (" + canciones.size() + ")";
	}
}
