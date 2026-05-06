package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.Enrollment;
import kz.aiu.learningplatform.entity.UserAccount;
import kz.aiu.learningplatform.repository.EnrollmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserAccountService userAccountService;
    private final CourseService courseService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserAccountService userAccountService,
            CourseService courseService
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.userAccountService = userAccountService;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public boolean isEnrolled(String email, Long courseId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId);
    }

    public boolean enroll(String email, Long courseId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        if (enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            return false;
        }

        Course course = courseService.findCourse(courseId);
        enrollmentRepository.save(new Enrollment(user, course));
        return true;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> findUserEnrollments(String email) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return enrollmentRepository.findAllByUserIdOrderByEnrolledAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public Enrollment findEnrollment(String email, Long courseId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return enrollmentRepository.findByUserIdAndCourseId(user.getId(), courseId)
                .orElseThrow(() -> new IllegalStateException("Course enrollment is required."));
    }

    @Transactional(readOnly = true)
    public long countCourseEnrollments(Long courseId) {
        return enrollmentRepository.countByCourseId(courseId);
    }
}
