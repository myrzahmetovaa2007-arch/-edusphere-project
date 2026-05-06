package kz.aiu.learningplatform.repository;

import kz.aiu.learningplatform.entity.LessonProgress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    Optional<LessonProgress> findByUserIdAndLessonId(Long userId, Long lessonId);

    long countByUserIdAndLessonCourseIdAndCompletedTrue(Long userId, Long courseId);

    @Query("""
            select lp.lesson.id
            from LessonProgress lp
            where lp.user.id = :userId
              and lp.lesson.course.id = :courseId
              and lp.completed = true
            """)
    List<Long> findCompletedLessonIds(Long userId, Long courseId);

    void deleteAllByLessonId(Long lessonId);

    void deleteAllByLessonCourseId(Long courseId);
}
