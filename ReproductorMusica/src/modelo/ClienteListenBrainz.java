package modelo;

public class ClienteListenBrainz {
	private String userToken;
	private String URL_API;
	
	
	public ClienteListenBrainz() {
		// TODO Auto-generated constructor stub
	}
	
	public boolean tieneToken() {
		return userToken.isEmpty();
	}
	public boolean enviarScrobble(RegistroScrobble registro) {
		String json = crearJsonLB(registro);
	}
	
	public String crearJsonLB(RegistroScrobble registro) {
		String json;
		
		return json;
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


	public void setURL_API(String uRL_API) {
		URL_API = uRL_API;
	}
	
}
