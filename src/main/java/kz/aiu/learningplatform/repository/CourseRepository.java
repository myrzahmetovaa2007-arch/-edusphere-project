package kz.aiu.learningplatform.repository;

import kz.aiu.learningplatform.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = "lessons")
    List<Course> findAllByOrderByTitleAsc();

    @EntityGraph(attributePaths = "lessons")
    Optional<Course> findWithLessonsById(Long id);
}
