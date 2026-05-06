package kz.aiu.learningplatform.service;

import java.util.List;
import kz.aiu.learningplatform.dto.CourseForm;
import kz.aiu.learningplatform.dto.LessonForm;
import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.Enrollment;
import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.repository.CourseRepository;
import kz.aiu.learningplatform.repository.CourseQuizRepository;
import kz.aiu.learningplatform.repository.EnrollmentRepository;
import kz.aiu.learningplatform.repository.LessonProgressRepository;
import kz.aiu.learningplatform.repository.LessonRepository;
import kz.aiu.learningplatform.repository.QuizAttemptRepository;
import kz.aiu.learningplatform.repository.QuizQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CourseManagementService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final CourseQuizRepository courseQuizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public CourseManagementService(
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            EnrollmentRepository enrollmentRepository,
            LessonProgressRepository lessonProgressRepository,
            CourseQuizRepository courseQuizRepository,
            QuizQuestionRepository quizQuestionRepository,
            QuizAttemptRepository quizAttemptRepository
    ) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.courseQuizRepository = courseQuizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional(readOnly = true)
    public Course findCourse(Long id) {
        return courseRepository.findWithLessonsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }

    @Transactional(readOnly = true)
    public Lesson findLesson(Long id) {
        return lessonRepository.findWithCourseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found: " + id));
    }

    public Course createCourse(CourseForm form) {
        Course course = new Course(
                form.getTitle().trim(),
                form.getDescription().trim(),
                form.getLevel().trim(),
                form.getDurationHours()
        );
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, CourseForm form) {
        Course course = findCourse(id);
        course.setTitle(form.getTitle().trim());
        course.setDescription(form.getDescription().trim());
        course.setLevel(form.getLevel().trim());
        course.setDurationHours(form.getDurationHours());
        return course;
    }

    public void deleteCourse(Long id) {
        quizAttemptRepository.deleteAllByQuizCourseId(id);
        quizQuestionRepository.deleteAllByQuizCourseId(id);
        courseQuizRepository.deleteAllByCourseId(id);
        lessonProgressRepository.deleteAllByLessonCourseId(id);
        enrollmentRepository.deleteAllByCourseId(id);
        courseRepository.delete(findCourse(id));
    }

    public Lesson createLesson(Long courseId, LessonForm form) {
        Course course = findCourse(courseId);
        Lesson lesson = new Lesson(
                form.getTitle().trim(),
                form.getContent().trim(),
                normalizeOptional(form.getVideoUrl()),
                form.getOrderNumber()
        );
        lesson.setCourse(course);
        Lesson saved = lessonRepository.save(lesson);
        syncEnrollmentProgressForCourse(courseId);
        return saved;
    }

    public Lesson updateLesson(Long lessonId, LessonForm form) {
        Lesson lesson = findLesson(lessonId);
        lesson.setTitle(form.getTitle().trim());
        lesson.setContent(form.getContent().trim());
        lesson.setVideoUrl(normalizeOptional(form.getVideoUrl()));
        lesson.setOrderNumber(form.getOrderNumber());
        return lesson;
    }

    public Long deleteLesson(Long lessonId) {
        Lesson lesson = findLesson(lessonId);
        Long courseId = lesson.getCourse().getId();
        lessonProgressRepository.deleteAllByLessonId(lessonId);
        lessonRepository.delete(lesson);
        syncEnrollmentProgressForCourse(courseId);
        return courseId;
    }

    public CourseForm toCourseForm(Course course) {
        CourseForm form = new CourseForm();
        form.setTitle(course.getTitle());
        form.setDescription(course.getDescription());
        form.setLevel(course.getLevel());
        form.setDurationHours(course.getDurationHours());
        return form;
    }

    public LessonForm toLessonForm(Lesson lesson) {
        LessonForm form = new LessonForm();
        form.setTitle(lesson.getTitle());
        form.setContent(lesson.getContent());
        form.setVideoUrl(lesson.getVideoUrl());
        form.setOrderNumber(lesson.getOrderNumber());
        return form;
    }

    private void syncEnrollmentProgressForCourse(Long courseId) {
        long totalLessons = lessonRepository.countByCourseId(courseId);
        List<Enrollment> enrollments = enrollmentRepository.findAllByCourseId(courseId);
        for (Enrollment enrollment : enrollments) {
            long completed = lessonProgressRepository.countByUserIdAndLessonCourseIdAndCompletedTrue(
                    enrollment.getUser().getId(),
                    courseId
            );
            int progress = totalLessons == 0 ? 0 : Math.round((completed * 100.0f) / totalLessons);
            enrollment.setProgressPercent(progress);
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
