package com.nexts.global.nexts_field_management_system.iam_authentication_service.application.config;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.nexts.global.nexts_field_management_system.iam_authentication_service.application.service.WebSocketService;

@Component
public class WebSocketEventListener {

  private final WebSocketService webSocketService;

  public WebSocketEventListener(WebSocketService webSocketService) {
    this.webSocketService = webSocketService;
  }

  @EventListener
  public void handleWebSocketConnectListener(SessionConnectedEvent event) {
    SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
    String sessionId = headers.getSessionId();
    webSocketService.registerSession(sessionId);
  }

  @EventListener
  public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
    SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.wrap(event.getMessage());
    String sessionId = headers.getSessionId();
    webSocketService.removeSession(sessionId);
  }
}