package com.quizduel.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizduel.model.GameMessage;
import com.quizduel.model.GameRoom;
import com.quizduel.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private GameService gameService;

    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode json = objectMapper.readTree(message.getPayload());
        String type = json.get("type").asText();

        System.out.println(type);

        switch (type) {
            case "CREATE_ROOM":
                String username = json.get("username").asText();
                String category = json.get("category").asText();
                GameRoom newRoom = gameService.createGame(username,category);

                newRoom.getSessions().put(username, session);

                String response = objectMapper.writeValueAsString(Map.of(
                        "type", "ROOM_CREATED",
                        "roomCode", newRoom.getRoomCode()
                ));
                session.sendMessage(new TextMessage(response));
                break;

            case "JOIN_ROOM":
                String roomCode = json.get("roomCode").asText();
                username = json.get("username").asText();
                gameService.joinRoom(roomCode, username, session);
                break;

            case "ANSWER":
                roomCode = json.get("roomCode").asText();
                username = json.get("username").asText();
                int answerIndex = json.get("answerIndex").asInt();
                gameService.submitAnswer(roomCode, username, answerIndex);
                break;

            case "SEND_MESSAGE":
                roomCode = json.get("roomCode").asText();
                String msg = json.get("message").asText();
                gameService.sendToRoom(roomCode, msg);
                break;
        }
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        gameService.removeSession(session);
    }
}