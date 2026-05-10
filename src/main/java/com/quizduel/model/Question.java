package com.quizduel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "questions")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String question;

    @ElementCollection
    @CollectionTable(name = "question_answers", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "answer")
    private List<String> answers;

    private int correctAnswerIndex;

    private String category;

    public String getCorrectAnswer() {
        return answers.get(correctAnswerIndex);
    }

    public List<String> getAllAnswers() {
        return answers;
    }

    public boolean isCorrect(String answer) {
        return answers.get(correctAnswerIndex).equals(answer);
    }

}
