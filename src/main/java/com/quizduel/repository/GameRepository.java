package com.quizduel.repository;

import com.quizduel.model.GameRoom;
import com.quizduel.model.Player;
import com.quizduel.service.GameService;
import org.springframework.stereotype.Repository;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class GameRepository {
    private final Map<String, GameRoom> gameRooms = new ConcurrentHashMap<>();

    public GameRoom createGameRoom(String username) {
        String roomCode = generateRoomCode();
        while (gameRooms.containsKey(roomCode)) {
            roomCode = generateRoomCode();
        }

        GameRoom gameRoom = new GameRoom(roomCode);
        Player player = new Player();
        player.setId(GameService.generateId());
        player.setUsername(username);
        player.setScore(0);
        gameRoom.getPlayers().put(username,player);
        gameRooms.put(roomCode, gameRoom);
        return gameRoom;
    }

    public GameRoom getGameRoom(String roomCode) {
        return gameRooms.get(roomCode);
    }

    public boolean roomExists(String roomCode) {
        return gameRooms.containsKey(roomCode);
    }

    public void removeGameRoom(String roomCode) {
        gameRooms.remove(roomCode);
    }



    public void removeSession(WebSocketSession session) {
        for (GameRoom room : gameRooms.values()) {
            room.getSessions().values().removeIf(s -> s.getId().equals(session.getId()));
        }
    }


    public void sendToPlayer(String roomCode, String username, String message) {
        GameRoom room = gameRooms.get(roomCode);
        if (room == null) return;

        WebSocketSession session = room.getSessions().get(username);
        if (session == null) return;

        try {
            session.sendMessage(new org.springframework.web.socket.TextMessage(message));
        } catch (Exception ignored) {}
    }

    public void sendToRoom(String roomCode, String message) {
        GameRoom room = gameRooms.get(roomCode);
        if (room == null) return;

        room.getSessions().values().forEach(session -> {
            try {
                session.sendMessage(new org.springframework.web.socket.TextMessage(message));
            } catch (Exception ignored) {}
        });
    }


    private String generateRoomCode() {
        int code = (int) (Math.random() * 9000) + 1000;
        return String.valueOf(code);
    }

    public Collection<GameRoom> getAllRooms() {
        return gameRooms.values();
    }
}