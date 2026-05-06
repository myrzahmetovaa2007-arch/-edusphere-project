package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.dto.CourseForm;
import kz.aiu.learningplatform.dto.LessonForm;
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
class CourseManagementServiceTests {

    @Autowired
    private CourseManagementService courseManagementService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private LessonProgressService lessonProgressService;

    @Autowired
    private CourseService courseService;

    @Test
    void createUpdateAndDeleteCourseWorks() {
        CourseForm form = new CourseForm();
        form.setTitle("Тестовый курс");
        form.setDescription("Описание тестового курса");
        form.setLevel("Начальный");
        form.setDurationHours(6);

        Course created = courseManagementService.createCourse(form);

        CourseForm update = new CourseForm();
        update.setTitle("Обновленный курс");
        update.setDescription("Новое описание");
        update.setLevel("Средний");
        update.setDurationHours(8);

        courseManagementService.updateCourse(created.getId(), update);
        Course updated = courseManagementService.findCourse(created.getId());

        assertThat(updated.getTitle()).isEqualTo("Обновленный курс");
        assertThat(updated.getDurationHours()).isEqualTo(8);

        courseManagementService.deleteCourse(created.getId());

        assertCourseLookupFails(created.getId());
    }

    @Test
    void addingLessonRecalculatesProgressForExistingEnrollment() {
        Course course = courseService.findAllCourses().stream()
                .filter(item -> "Spring Boot Web".equals(item.getTitle()))
                .findFirst()
                .orElseThrow();
        enrollmentService.enroll("student@platform.local", course.getId());

        Lesson existingLesson = course.getLessons().get(0);
        lessonProgressService.completeLesson("student@platform.local", existingLesson.getId());
        Enrollment before = enrollmentService.findEnrollment("student@platform.local", course.getId());
        assertThat(before.getProgressPercent()).isEqualTo(50);

        LessonForm newLesson = new LessonForm();
        newLesson.setTitle("Новый урок");
        newLesson.setContent("Новый учебный материал");
        newLesson.setVideoUrl("");
        newLesson.setOrderNumber(3);

        Lesson createdLesson = courseManagementService.createLesson(course.getId(), newLesson);
        Enrollment afterCreate = enrollmentService.findEnrollment("student@platform.local", course.getId());
        assertThat(afterCreate.getProgressPercent()).isEqualTo(33);

        courseManagementService.deleteLesson(createdLesson.getId());
        Enrollment afterDelete = enrollmentService.findEnrollment("student@platform.local", course.getId());
        assertThat(afterDelete.getProgressPercent()).isEqualTo(50);
    }

    private void assertCourseLookupFails(Long courseId) {
        try {
            courseManagementService.findCourse(courseId);
        } catch (IllegalArgumentException ex) {
            assertThat(ex.getMessage()).contains("Course not found");
            return;
        }
        throw new AssertionError("Expected course lookup to fail after deletion");
    }
}
