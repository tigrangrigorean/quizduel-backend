package com.quizduel.repository;

import com.quizduel.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question,Long> {

    List<Question> findByCategory(String category);

    @Query("SELECT DISTINCT q.category FROM Question q")
    List<String> findAllCategories();
}