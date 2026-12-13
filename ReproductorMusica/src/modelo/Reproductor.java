package modelo;

import java.util.List;
import java.util.ArrayList;
import javax.swing.Timer;
import javazoom.jl.player.advanced.AdvancedPlayer; //Para hacer que el despause sea exactamente en donde se puasó.
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;
import javazoom.jl.decoder.Bitstream;
import java.io.FileInputStream;

public class Reproductor {
	private final static int SALTO_SEGUNDOS = 15;
	private List<Cancion> colaReproduccion;
	private Cancion cancionActual;
	private boolean play;
	private Timer relojReproductor;
	private RastreadorScrobble scrobble;
	private int segundosTranscurridos; // Para el reloj
	private AdvancedPlayer playerActual; // Cambias el tipo de Player a AdvancedPlayer
    private int framePausado = 0;        // Aquí guardas el frame donde se pausó
    private Bitstream bitstream;         // Necesario para AdvancedPlayer
	
	
	
	public Reproductor() {
        this.colaReproduccion = new ArrayList<>();
        this.cancionActual = null; 
        this.play = false;
        this.relojReproductor = new Timer(1000, e -> {
    		if (this.play) {
        	this.segundosTranscurridos++;
    	}
		}); //Actualiza cada segundo el Timer 
        this.scrobble = new RastreadorScrobble(); 
    }

	public Reproductor(Cancion cancion) { //Llama al constructor sin parámetros.
        this();
        if (cancion != null) {
            this.colaReproduccion.add(cancion);
            this.cancionActual = cancion;
        }
    }

	public Reproductor(List<Cancion> listaParaReproducir) {
        this(); 
        if (listaParaReproducir != null && !listaParaReproducir.isEmpty()) {//¿La lista existe y si si, tiene músicas?
            this.colaReproduccion.addAll(listaParaReproducir);
            this.cancionActual = this.colaReproduccion.get(0);
        }
    }

	
	public void reproducir(Cancion cancion) {
    	if (cancion == null) {
       		return; 
    	}
    	if (cancion.getPath() == null || cancion.getPath().trim().isEmpty()) {
        	return;
    	} //No se ejecuta nada si cancion = null
    	pausar();
		if (this.cancionActual != null && !this.cancionActual.equals(cancion)) {
        this.framePausado = 0; 
    	}
		try {
		FileInputStream fis = new FileInputStream(cancion.getPath());
		this.bitstream = new Bitstream(fis);
		this.playerActual = new AdvancedPlayer(bitstream);
	
		// Aquí está la magia: empezar desde el frame guardado (0 si es nueva)
		int frameInicio = (cancionActual != null && cancionActual.equals(cancion)) ? framePausado : 0;
	
		// Listener para saber cuándo se detiene y guardar el frame
		this.playerActual.setPlayBackListener(new PlaybackListener() {
			@Override
			public void playbackFinished(PlaybackEvent evt) {
				framePausado = evt.getFrame(); // Guarda el frame al pausar/detener
			}
		});

		new Thread(() -> {
			try {
				this.play = true;
				this.playerActual.play(frameInicio, Integer.MAX_VALUE);
				this.play = false;
			} catch (Exception e) {
				this.play = false;
			}
		}).start();
		
        iniciarReloj();
        if (scrobble != null) {
            scrobble.iniciarPista(cancion);
		}

    	} catch (Exception e) {
        this.play = false;
        this.playerActual = null;
    	}
		}

	public void pausar() {
    	if (playerActual != null) {
        	playerActual.close();
        	playerActual = null;
    	}
    	this.play = false;
    	if (relojReproductor != null) {
        	relojReproductor.stop();
    	}
	}

	public void adelantar15Segundos() {
    	if (playerActual == null || bitstream == null) {
        	return; 
    	}

    	try {
        	javazoom.jl.decoder.Header header = bitstream.readFrame();
        	if (header != null) {
            	int framesPorSegundo = (int) (1000.0 / header.ms_per_frame());
            	int framesASaltar = framesPorSegundo * SALTO_SEGUNDOS; 
            	int nuevoFrame = framePausado + framesASaltar;

            if (playerActual != null) {
                playerActual.close();
                playerActual = null;
            }

            FileInputStream fis = new FileInputStream(cancionActual.getPath());
            this.bitstream = new Bitstream(fis);
            this.playerActual = new AdvancedPlayer(bitstream);
            this.framePausado = nuevoFrame;

            this.playerActual.setPlayBackListener(new PlaybackListener() {
                @Override
                public void playbackFinished(PlaybackEvent evt) {
                    framePausado = evt.getFrame();
                }
            });

            new Thread(() -> {
			try {
				this.play = true;
				this.playerActual.play(nuevoFrame, Integer.MAX_VALUE);
				this.play = false;
			} catch (Exception e) {
                    this.play = false;
			}
            }).start();
        	}
    		} catch (Exception e) {
        	// Silencio total: si falla (ej. se acabó la canción), no hacemos nada.
    		}
	}

	public void retroceder15Segundos() {
    	if (playerActual == null || bitstream == null) {
        	return;
		}

    	try {
        	javazoom.jl.decoder.Header header = bitstream.readFrame();
        	if (header != null) {
            	int framesPorSegundo = (int) (1000.0 / header.ms_per_frame());
            	int framesASaltar = framesPorSegundo * SALTO_SEGUNDOS;
            	int nuevoFrame = framePausado - framesASaltar;

            	if (nuevoFrame < 0) {
                	nuevoFrame = 0;
            	}

            	if (playerActual != null) {
			 		playerActual.close();
                	playerActual = null;
            	}

            	FileInputStream fis = new FileInputStream(cancionActual.getPath());
            	this.bitstream = new Bitstream(fis);
            	this.playerActual = new AdvancedPlayer(bitstream);
            	this.framePausado = nuevoFrame;

            	this.playerActual.setPlayBackListener(new PlaybackListener() {
                @Override
                public void playbackFinished(PlaybackEvent evt) {
                    framePausado = evt.getFrame();
                }
            	});

            	new Thread(() -> {
                try {
                    this.play = true;
                    this.playerActual.play(nuevoFrame, Integer.MAX_VALUE);
                    this.play = false;
                } catch (Exception e) {
                    this.play = false;
                }
            }).start();
        	}
    		} catch (Exception e) {
        	// Silencio total.
    		}
	}

    public void siguienteCancion() {
        // Validamos que haya canciones en la cola
        if (colaReproduccion.isEmpty() || cancionActual == null) {
            return; 
        }
        int indiceActual = colaReproduccion.indexOf(cancionActual);
        int siguienteIndice = (indiceActual + 1) % colaReproduccion.size();
        Cancion siguiente = colaReproduccion.get(siguienteIndice);
        this.framePausado = 0; 
        reproducir(siguiente);
    }

    public void anteriorCancion() {
        if (colaReproduccion.isEmpty() || cancionActual == null) {
            return;
        }
        int indiceActual = colaReproduccion.indexOf(cancionActual);
        int anteriorIndice = indiceActual - 1;
        if (anteriorIndice < 0) {
            anteriorIndice = colaReproduccion.size() - 1; 
        }
        Cancion anterior = colaReproduccion.get(anteriorIndice);
        this.framePausado = 0; 
        reproducir(anterior);
    }

    public void iniciarReloj() {
        // Reiniciamos el contador de segundos al empezar una canción
        this.segundosTranscurridos = 0;
        // Si el reloj ya estaba corriendo, lo detenemos para que no se dupliquen los latidos
        if (relojReproductor.isRunning()) {
            relojReproductor.stop();
        }
        // Arrancamos el reloj
        relojReproductor.start();
    }

    public boolean estaReproduciendo() {
        return this.play;
    }

	public int getSegundosTranscurridos() {
    	return segundosTranscurridos;
	}
	
}

	public RastreadorScrobble getScrobble() {
		return scrobble;
	}

	public void setScrobble(RastreadorScrobble scrobble) {
		this.scrobble = scrobble;
	}
}
