package com.chat.wsserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatHandler extends TextWebSocketHandler {

    // Guarda todas las sesiones conectadas: id de sesión -> sesión
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.put(session.getId(), session);
        System.out.println("Cliente conectado: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // Parseamos el JSON que llega del cliente
        ChatMessage chatMessage = mapper.readValue(message.getPayload(), ChatMessage.class);

        System.out.println("Mensaje recibido de " + chatMessage.getSender() + ": " + chatMessage.getContent());

        // Reenviamos el mensaje a TODOS los clientes conectados (broadcast)
        broadcast(chatMessage);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session.getId());
        System.out.println("Cliente desconectado: " + session.getId());
    }

    private void broadcast(ChatMessage chatMessage) throws IOException {
        String json = mapper.writeValueAsString(chatMessage);
        TextMessage textMessage = new TextMessage(json);

        for (WebSocketSession session : sessions.values()) {
            if (session.isOpen()) {
                session.sendMessage(textMessage);
            }
        }
    }
}