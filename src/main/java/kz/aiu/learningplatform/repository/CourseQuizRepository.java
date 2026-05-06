package kz.aiu.learningplatform.repository;

import java.util.List;
import java.util.Optional;
import kz.aiu.learningplatform.entity.CourseQuiz;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseQuizRepository extends JpaRepository<CourseQuiz, Long> {

    @EntityGraph(attributePaths = {"course", "questions"})
    Optional<CourseQuiz> findWithCourseAndQuestionsById(Long id);

    @EntityGraph(attributePaths = {"course", "questions"})
    List<CourseQuiz> findAllByCourseIdOrderByOrderNumberAsc(Long courseId);

    void deleteAllByCourseId(Long courseId);
}
