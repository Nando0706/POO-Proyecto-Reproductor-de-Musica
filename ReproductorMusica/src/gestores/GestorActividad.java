package gestores;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import modelo.Cancion;
import modelo.ClienteListenBrainz;
import modelo.RegistroScrobble;

public class GestorActividad {
	private List<RegistroScrobble> historial;
	private ClienteListenBrainz cliente;
	private DAOActividad dao;
	private final Object lock = new Object();
	private final ExecutorService executor;

	public GestorActividad(DAOActividad dao, ClienteListenBrainz cliente) {
		this.dao = dao;
		this.cliente = cliente;
		this.historial = new ArrayList<>();
		this.executor = Executors.newSingleThreadExecutor(runnable -> {
			Thread hilo = new Thread(runnable, "gestor-actividad-worker");
			hilo.setDaemon(true);
			return hilo;
		});
	}

	public void inicializarActividad() {
		dao.crearCarpeta();
		List<RegistroScrobble> cargado = dao.cargarActividad();
		synchronized (lock) {
			this.historial = (cargado != null) ? new ArrayList<>(cargado) : new ArrayList<>();
		}
	}

	public void registrarCancionActual(Cancion cancion) {
		if (cancion == null) {
			return;
		}
		long timestamp = Instant.now().getEpochSecond();
		executor.submit(() -> {
			RegistroScrobble registro = new RegistroScrobble(cancion, timestamp);
			List<RegistroScrobble> copia;
			synchronized (lock) {
				historial.add(0, registro);
				copia = new ArrayList<>(historial);
			}
			dao.guardarActividad(copia);

			if (cliente != null && cliente.enviarScrobble(registro)) {
				synchronized (lock) {
					registro.setSincronizado(true);
					copia = new ArrayList<>(historial);
				}
				dao.guardarActividad(copia);
			}
		});
	}

	public void notificarReproduccion(Cancion cancion) {
		if (cancion == null || cliente == null) {
			return;
		}
		executor.submit(() -> cliente.enviarPlayingNow(cancion));
	}

	public void sincronizarPendientes() {
		if (cliente == null || !cliente.tieneToken()) {
			return;
		}
		executor.submit(() -> {
			List<RegistroScrobble> noSincronizados = new ArrayList<>();
			synchronized (lock) {
				for (RegistroScrobble reg : historial) {
					if (!reg.isSincronizado()) {
						noSincronizados.add(reg);
					}
				}
			}

			if (!noSincronizados.isEmpty() && cliente.enviarPaqueteScrobble(noSincronizados)) {
				List<RegistroScrobble> copia;
				synchronized (lock) {
					for (RegistroScrobble reg : noSincronizados) {
						reg.setSincronizado(true);
					}
					copia = new ArrayList<>(historial);
				}
				dao.guardarActividad(copia);
			}
		});
	}

	public List<RegistroScrobble> getHistorial() {
		synchronized (lock) {
			return new ArrayList<>(historial);
		}
	}

	public ClienteListenBrainz getCliente() {
		return cliente;
	}

	public void cerrar() {
		executor.shutdown();
	}
}
