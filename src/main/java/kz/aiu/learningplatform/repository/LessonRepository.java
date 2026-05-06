package kz.aiu.learningplatform.repository;

import kz.aiu.learningplatform.entity.Lesson;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @EntityGraph(attributePaths = "course")
    Optional<Lesson> findWithCourseById(Long id);

    long countByCourseId(Long courseId);
}
