package modelo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class ClienteListenBrainz {
	private String userToken;
	private final String URL_API = "https://api.listenbrainz.org/1/submit-listens";;
	private final HttpClient httpClient;
	
	
	public ClienteListenBrainz(String userToken) {
        this.userToken = userToken;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }
	
	public boolean tieneToken() {
		return userToken != null && !userToken.isBlank();
	}
	
	public boolean enviarPlayingNow(Cancion cancion) {
		if (!tieneToken() || cancion == null) return false;
		JsonObject item = crearPayload(cancion.getNombre(),cancion.getAutores(), cancion.getAlbum(),(int)cancion.getDuracion(),null);
		String jsonBody = construirDocumentoJson("playing_now", Collections.singletonList(item));
        return enviarPeticionHttp(jsonBody);
	}
	
	
	public boolean enviarScrobble(RegistroScrobble registro) {
		if (!tieneToken() || registro == null) return false;

        JsonObject item = crearPayload(
                registro.getNombre(),
                registro.getAutores(),
                registro.getAlbum(),
                registro.getTiempoEscuchado(),
                registro.getTimestamp()
        );

        String jsonBody = construirDocumentoJson("single", Collections.singletonList(item));
        return enviarPeticionHttp(jsonBody);
		
	}
	
	
	public boolean enviarPaqueteScrobble(List<RegistroScrobble> listaScrobbles) {
        if (!tieneToken() || listaScrobbles == null || listaScrobbles.isEmpty()) return false;

        List<JsonObject> items = new ArrayList<>();
        for (RegistroScrobble r : listaScrobbles) {
            items.add(crearPayload(
                    r.getNombre(),
                    r.getAutores(),
                    r.getAlbum(),
                    r.getTiempoEscuchado(),
                    r.getTimestamp()
            ));
        }

        String jsonBody = construirDocumentoJson("import", items);
        return enviarPeticionHttp(jsonBody);
    }
	
	
	
	private JsonObject crearPayload (String titulo, List<String> autores, String album,
            int duracionSegundos, Long timestamp ) {
		JsonObject additionalInfo = new JsonObject();
		additionalInfo.addProperty("media_player", "otyx");
		
		if (duracionSegundos>0) additionalInfo.addProperty( "duration_ms", duracionSegundos*1000L);
		JsonObject metadatosCancion = new JsonObject();
		
		metadatosCancion.add("additional_info", additionalInfo);
		
		String artistas="Artista desconocido";
		if (autores != null && !autores.isEmpty()) artistas=String.join(", ", autores);
		metadatosCancion.addProperty("artist_name", artistas);
		metadatosCancion.addProperty("track_name", titulo);
		if (album != null && !album.isBlank() && !album.equalsIgnoreCase("Album desconocido")) {
            metadatosCancion.addProperty("release_name", album);
        }
		
		JsonObject payload = new JsonObject();
		if (timestamp != null) {
            payload.addProperty("listened_at", timestamp);
        }
		payload.add("track_metadata", metadatosCancion);
		return payload;
	}
	
	private String construirDocumentoJson(String listenType, List<JsonObject> items) {
        JsonArray payloadArray = new JsonArray();
        for (JsonObject item : items) {
            payloadArray.add(item);
        }

        JsonObject raiz = new JsonObject();
        raiz.addProperty("listen_type", listenType);
        raiz.add("payload", payloadArray);

        return raiz.toString();
    }
	
	
	private boolean enviarPeticionHttp(String jsonBody) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL_API))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Token " + userToken.trim())
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return true;
            } else {
                System.err.println("Error ListenBrainz (" + response.statusCode() + "): " + response.body());
                return false;
            }
        } catch (Exception e) {
            // Si no hay internet o falla el timeout, devuelve false para quedar pendiente en local
            System.err.println("Sin conexión con ListenBrainz: " + e.getMessage());
            return false;
        }
    }
	
	public String getUserToken() {
		return userToken;
	}


	public void setUserToken(String userToken) {
		this.userToken = userToken;
	}


	public String getURL_API() {
		return URL_API;
	}

	
}
