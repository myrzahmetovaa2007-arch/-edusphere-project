package kz.aiu.learningplatform.service;

import java.util.List;
import kz.aiu.learningplatform.entity.Enrollment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EnrollmentServiceTests {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private CourseService courseService;

    @Test
    void enrollCreatesSingleEnrollmentForUserAndCourse() {
        Long courseId = courseService.findAllCourses().get(0).getId();

        boolean firstAttempt = enrollmentService.enroll("student@platform.local", courseId);
        boolean secondAttempt = enrollmentService.enroll("student@platform.local", courseId);
        List<Enrollment> enrollments = enrollmentService.findUserEnrollments("student@platform.local");

        assertThat(firstAttempt).isTrue();
        assertThat(secondAttempt).isFalse();
        assertThat(enrollments)
                .extracting(enrollment -> enrollment.getCourse().getId())
                .contains(courseId);
    }
}
