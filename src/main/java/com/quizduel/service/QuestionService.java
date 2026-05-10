package com.quizduel.service;

import com.quizduel.model.Question;
import com.quizduel.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class QuestionService {


    private List<Question> questions = new ArrayList<>();

    private final QuestionRepository questionRepository;

    @Autowired
    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public void init(String category) {
        questions = questionRepository.findByCategory(category);
    }

    public Question[] getQuestions(int count) {
        if (count > questions.size()) {
            count = questions.size();
        }

        List<Question> shuffled = new ArrayList<>(questions);
        java.util.Collections.shuffle(shuffled);

        return shuffled.subList(0, count).toArray(new Question[0]);
    }

    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + id));
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsByCategory(String category) {
        return questionRepository.findByCategory(category);
    }

    public Question updateQuestion(Long id, Question updatedQuestion) {
        Question existing = getQuestionById(id);

        existing.setQuestion(updatedQuestion.getQuestion());
        existing.setAnswers(updatedQuestion.getAnswers());
        existing.setCorrectAnswerIndex(updatedQuestion.getCorrectAnswerIndex());
        existing.setCategory(updatedQuestion.getCategory());

        return questionRepository.save(existing);
    }

    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new RuntimeException("Question not found with id: " + id);
        }
        questionRepository.deleteById(id);
    }

    public List<String> getAllCategories() {
        return questionRepository.findAllCategories();
    }

}
