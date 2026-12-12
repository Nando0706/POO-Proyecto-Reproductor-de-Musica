package gestores;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import modelo.Cancion;
import modelo.ClienteListenBrainz;
import modelo.RegistroScrobble;

public class GestorActividad {
	private List<RegistroScrobble> historial;
	private ClienteListenBrainz cliente;
	private DAOActividad dao;
	
	public GestorActividad(DAOActividad dao, ClienteListenBrainz cliente) {
        this.dao = dao;
        this.cliente = cliente;
        this.historial = new ArrayList<>();
    }
	
	public void inicializarActividad() {
		dao.crearCarpeta();
		historial=dao.cargarActividad();
	}
	public void registrarCancionActual(Cancion cancion) {
		long timestamp = Instant.now().getEpochSecond();
		RegistroScrobble registro = new RegistroScrobble(cancion, timestamp);
		historial.add(0, registro);
		dao.guardarActividad(historial);
		if (cliente!=null && cliente.enviarScrobble(registro)) {
			registro.setSincronizado(true);
		}
		
	}
	
	public void notificarReproduccion(Cancion cancion) {
		if (cliente!=null)
		cliente.enviarPlayingNow(cancion);
	}
	
	
	public void sincronizarPendientes() {
		List<RegistroScrobble> noSincronizado= new ArrayList<RegistroScrobble>();
		for (RegistroScrobble reg : historial) {
			if(!reg.isSincronizado()) {
				noSincronizado.add(reg);
			}
		}
		if (!noSincronizado.isEmpty()) {
			if (cliente.enviarPaqueteScrobble(noSincronizado)) {
				for (RegistroScrobble reg : historial) {
					if(!reg.isSincronizado()) {
						reg.setSincronizado(true);
						dao.guardarActividad(historial);
					}
				}
			}
		}
	}
	
}
