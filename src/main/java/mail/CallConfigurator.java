package mail;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

public class CallConfigurator extends ServerEndpointConfig.Configurator
{
	@Override
	public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response)
	{
		Object sessionObject = request.getHttpSession();
		
		if(sessionObject instanceof HttpSession)
		{
			HttpSession httpSession = (HttpSession) sessionObject;
			
			Object user = httpSession.getAttribute("user");
			if(user != null)
			{
				config.getUserProperties().put("user", user.toString());
			}
		}
	}
}
