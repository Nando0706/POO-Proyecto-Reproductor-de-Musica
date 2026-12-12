package modelo;

import java.util.List;

public class RegistroScrobble {
	private String nombre;
	private List<String> autores;
	private String album;
	private int tiempoEscuchado;
	private long timestamp;
	private boolean sincronizado;
	
	
	public RegistroScrobble() {
		// TODO Auto-generated constructor stub
	}
	public RegistroScrobble(Cancion cancion,long timestamp) {
		nombre=cancion.getNombre()	;
		autores=cancion.getAutores();
		album=cancion.getAlbum();
		this.timestamp=timestamp;
		sincronizado=false;
		// TODO Auto-generated constructor stub
	}



	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public List<String> getAutores() {
		return autores;
	}


	public void setAutores(List<String> autores) {
		this.autores = autores;
	}


	public String getAlbum() {
		return album;
	}


	public void setAlbum(String album) {
		this.album = album;
	}


	public int getTiempoEscuchado() {
		return tiempoEscuchado;
	}


	public void setTiempoEscuchado(int tiempoEscuchado) {
		this.tiempoEscuchado = tiempoEscuchado;
	}


	public long getTimestamp() {
		return timestamp;
	}


	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}


	public boolean isSincronizado() {
		return sincronizado;
	}


	public void setSincronizado(boolean sincronizado) {
		this.sincronizado = sincronizado;
	}
	
	

}
