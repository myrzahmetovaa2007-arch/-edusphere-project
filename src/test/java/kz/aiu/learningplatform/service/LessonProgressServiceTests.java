package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.Enrollment;
import kz.aiu.learningplatform.entity.Lesson;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class LessonProgressServiceTests {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonProgressService lessonProgressService;

    @Test
    void completeLessonUpdatesEnrollmentProgress() {
        Course course = courseService.findAllCourses().stream()
                .filter(item -> item.getLessons().size() >= 2)
                .findFirst()
                .orElseThrow();
        Lesson lesson = course.getLessons().get(0);

        enrollmentService.enroll("student@platform.local", course.getId());

        boolean firstAttempt = lessonProgressService.completeLesson("student@platform.local", lesson.getId());
        boolean secondAttempt = lessonProgressService.completeLesson("student@platform.local", lesson.getId());
        Enrollment enrollment = enrollmentService.findEnrollment("student@platform.local", course.getId());

        assertThat(firstAttempt).isTrue();
        assertThat(secondAttempt).isFalse();
        assertThat(enrollment.getProgressPercent()).isEqualTo(50);
    }
}
