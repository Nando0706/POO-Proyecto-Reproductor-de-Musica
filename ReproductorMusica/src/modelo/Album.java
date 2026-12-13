package modelo;

public class Album extends Coleccion {
	private String autor;
	private String propietario; // Quién tiene los derechos, o quién es la disquera
	private String portada; // Path de la imagen
	private int anio;

	public Album() {
		super();
	}

	public Album(String nombre, String autor, int anio, String portada) {
		super(nombre);
		this.autor = (autor != null) ? autor : "Artista Desconocido";
		this.anio = anio;
		this.portada = (portada != null) ? portada : "";
	}

	public void agregarCancion(Cancion cancion) {
		if (cancion != null && !this.canciones.contains(cancion)) {
			this.canciones.add(cancion);
		}
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getPropietario() {
		return propietario;
	}

	public void setPropietario(String propietario) {
		this.propietario = propietario;
	}

	public String getPortada() {
		return portada;
	}

	public void setPortada(String portada) {
		this.portada = portada;
	}

	public int getAnio() {
		return anio;
	}

	public void setAnio(int anio) {
		this.anio = anio;
	}

	@Override
	public String toString() {
		if (autor != null && !autor.isBlank()) {
			return nombre + " - " + autor;
		}
		return nombre;
	}
}
