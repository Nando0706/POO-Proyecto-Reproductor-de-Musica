package modelo;

import java.util.ArrayList;
import java.util.List;

public abstract class Coleccion {
	protected String nombre;
	protected List<Cancion> canciones;

	public Coleccion() {
		this.nombre = "";
		this.canciones = new ArrayList<>();
	}

	public Coleccion(String nombre) {
		this.nombre = (nombre != null) ? nombre : "";
		this.canciones = new ArrayList<>();
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = (nombre != null) ? nombre : "";
	}

	public List<Cancion> getCanciones() {
		return canciones;
	}

	public void setCanciones(List<Cancion> canciones) {
		this.canciones = (canciones != null) ? canciones : new ArrayList<>();
	}

	public int getNumeroCanciones() {
		return canciones.size();
	}

	public double getDuracion() {
		double total = 0;
		for (Cancion cancion : canciones) {
			if (cancion != null) {
				total += cancion.getDuracion();
			}
		}
		return total;
	}

	public List<Cancion> buscarCancion(String texto) {
		List<Cancion> coincidencias = new ArrayList<>();
		if (texto == null || texto.isBlank()) {
			coincidencias.addAll(canciones);
			return coincidencias;
		}

		String busqueda = normalizarTexto(texto);
		for (Cancion cancion : canciones) {
			if (cancion == null) {
				continue;
			}
			boolean coincideNombre = normalizarTexto(cancion.getNombre()).contains(busqueda);
			boolean coincideAlbum = normalizarTexto(cancion.getAlbum()).contains(busqueda);
			boolean coincideAutor = false;
			if (cancion.getAutores() != null) {
				for (String autor : cancion.getAutores()) {
					if (normalizarTexto(autor).contains(busqueda)) {
						coincideAutor = true;
						break;
					}
				}
			}

			if (coincideNombre || coincideAlbum || coincideAutor) {
				coincidencias.add(cancion);
			}
		}
		return coincidencias;
	}

	private String normalizarTexto(String texto) {
		if (texto == null) {
			return "";
		}
		return texto.toLowerCase().replaceAll("\\s+", "");
	}
}
