package modelo;

import java.time.LocalDate;

public class Playlist extends Coleccion {
	private String creador;
	private String portada; // Path de la imagen
	private LocalDate fechaCreacion; // java.time
	private String descripcion;

	public Playlist() {
		super();
		this.creador = "";
		this.portada = "";
		this.fechaCreacion = LocalDate.now();
		this.descripcion = "";
	}

	public Playlist(String nombre, String creador, String descripcion) {
		super(nombre);
		this.creador = (creador != null) ? creador : "";
		this.descripcion = (descripcion != null) ? descripcion : "";
		this.fechaCreacion = LocalDate.now();
		this.portada = "";
	}

	public void agregarCancion(Cancion cancion) {
		if (cancion == null) {
			return;
		}
		if (cancion.getPath() != null) {
			for (Cancion existente : this.canciones) {
				if (existente != null && cancion.getPath().equals(existente.getPath())) {
					return;
				}
			}
		}
		this.canciones.add(cancion);
	}

	public void eliminarCancion(Cancion cancion) {
		if (cancion == null) {
			return;
		}
		if (cancion.getPath() != null) {
			this.canciones.removeIf(c -> c != null && cancion.getPath().equals(c.getPath()));
		} else {
			this.canciones.remove(cancion);
		}
	}

	public String getCreador() {
		return creador;
	}

	public void setCreador(String creador) {
		this.creador = creador;
	}

	public String getPortada() {
		return portada;
	}

	public void setPortada(String portada) {
		this.portada = portada;
	}

	public LocalDate getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDate fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	@Override
	public String toString() {
		return nombre;
	}
}
