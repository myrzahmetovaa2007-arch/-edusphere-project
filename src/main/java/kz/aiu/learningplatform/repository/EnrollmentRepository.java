package kz.aiu.learningplatform.repository;

import kz.aiu.learningplatform.entity.Enrollment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    long countByCourseId(Long courseId);

    Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

    List<Enrollment> findAllByCourseId(Long courseId);

    void deleteAllByCourseId(Long courseId);

    @EntityGraph(attributePaths = "course")
    List<Enrollment> findAllByUserIdOrderByEnrolledAtDesc(Long userId);
}
