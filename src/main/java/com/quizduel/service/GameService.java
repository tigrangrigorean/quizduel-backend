package com.quizduel.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizduel.model.GameRoom;
import com.quizduel.model.Player;
import com.quizduel.model.Question;
import com.quizduel.repository.GameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

@Service
public class GameService {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private QuestionService questionService;

    private ObjectMapper objectMapper = new ObjectMapper();

    // Создание комнаты с вопросами
    public GameRoom createGame(String username,String category) {
        GameRoom room = gameRepository.createGameRoom(username);

        questionService.init(category);

        Question[] questions = questionService.getQuestions(5);
        room.setQuestions(java.util.Arrays.asList(questions));


        room.setPlayers(new ConcurrentHashMap<>());

        // Инициализация прогресса игрока
        room.setProgressOfPlayers(new ConcurrentHashMap<>());


        return room;
    }

    public void joinRoom(String roomCode, String username, WebSocketSession session) {
        GameRoom room = gameRepository.getGameRoom(roomCode);
        if (room == null) throw new IllegalArgumentException("Room not found");

        // Добавляем игрока
        room.getPlayers().putIfAbsent(username, new Player() {{
            setId(generateId());
            setUsername(username);
            setScore(0);
        }});

        room.getProgressOfPlayers().putIfAbsent(username, 0);
        room.getSessions().put(username, session);

        System.out.println(room.getPlayers().size());

        try {
            String json = objectMapper.writeValueAsString(new java.util.HashMap<String, Object>() {{
                put("type", "PROGRESS_UPDATE");
                put("progress",room.getProgressOfPlayers());
                put("questionsQuantity",room.getQuestions().size());
            }});
            sendToRoom(room.getRoomCode(), json);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (room.getPlayers().size() == 2) {
            room.getPlayers().forEach((playerUsername, playerObj) -> {
                WebSocketSession playerSession = room.getSessions().get(playerUsername);
                if (playerSession != null && playerSession.isOpen()) {
                    sendNextQuestion(roomCode, playerUsername);
                }
            });
        }
    }


    public void sendNextQuestion(String roomCode, String username) {
        GameRoom room = gameRepository.getGameRoom(roomCode);
        if (room == null) return;

        Player player = room.getPlayers().get(username);
        if (player == null) return;

        int idx = room.getProgressOfPlayers().getOrDefault(username, 0);
        if (idx >= room.getQuestions().size()) {
            sendToPlayer(roomCode, username, "{\"type\":\"GAME_OVER\",\"score\":" + player.getScore() + "}");
            return;
        }

        Question q = room.getQuestions().get(idx);

        try {
            String json = objectMapper.writeValueAsString(new java.util.HashMap<String, Object>() {{
                put("type", "QUESTION");
                put("question", q.getQuestion());
                put("options", q.getAllAnswers());
            }});
            sendToPlayer(roomCode, username, json);
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String json = objectMapper.writeValueAsString(new java.util.HashMap<String, Object>() {{
                put("type", "PROGRESS_UPDATE");
                put("progress",room.getProgressOfPlayers());
                put("questionsQuantity",room.getQuestions().size());
            }});
            sendToRoom(roomCode, json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitAnswer(String roomCode, String username, int answerIndex) {
        GameRoom room = gameRepository.getGameRoom(roomCode);
        if (room == null) return;

        Player player = room.getPlayers().get(username);
        if (player == null) return;

        int idx = room.getProgressOfPlayers().getOrDefault(username, 0);
        if (idx >= room.getQuestions().size()) return;

        Question q = room.getQuestions().get(idx);
        if (q.getAllAnswers().get(answerIndex).equals(q.getCorrectAnswer())) {
            player.setScore(player.getScore() + 1);
        }

        room.getProgressOfPlayers().put(username, idx + 1);


        try {
            String json = objectMapper.writeValueAsString(new java.util.HashMap<String, Object>() {{
                put("type", "ANSWER_RESULT");
                put("correct", q.getCorrectAnswer());
                put("score", player.getScore());
            }});
            sendToPlayer(roomCode, username, json);
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String json = objectMapper.writeValueAsString(new java.util.HashMap<String, Object>() {{
                put("type", "PROGRESS_UPDATE");
                put("progress",room.getProgressOfPlayers());
                put("questionsQuantity",room.getQuestions().size());
            }});
            sendToRoom(roomCode, json);
        } catch (Exception e) {
            e.printStackTrace();
        }


        sendNextQuestion(roomCode, username);
    }

    public void sendToRoom(String roomCode, String message) {
        GameRoom room = gameRepository.getGameRoom(roomCode);
        if (room == null) return;

        room.getSessions().values().forEach(session -> {
            try {
                session.sendMessage(new org.springframework.web.socket.TextMessage(message));
            } catch (Exception ignored) {}
        });
    }

    public void sendToPlayer(String roomCode, String username, String message) {
        GameRoom room = gameRepository.getGameRoom(roomCode);
        if (room == null) return;

        WebSocketSession session = room.getSessions().get(username);
        if (session == null) return;

        try {
            session.sendMessage(new org.springframework.web.socket.TextMessage(message));
        } catch (Exception ignored) {}
    }

    public void removeSession(WebSocketSession session) {
        for (GameRoom room : gameRepository.getAllRooms()) {
            room.getSessions().values().removeIf(s -> s.getId().equals(session.getId()));
        }
    }

    public static String generateId() {
        return UUID.randomUUID().toString();
    }
}
