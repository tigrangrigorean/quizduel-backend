package com.quizduel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameRoom {
    private String roomCode;
    private boolean gameStarted;
    private List<Question> questions;
    private ConcurrentHashMap<String, Player> players = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Integer> progressOfPlayers = new ConcurrentHashMap<>();
    private Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public GameRoom(String roomCode) {
        this.roomCode = roomCode;
    }
}