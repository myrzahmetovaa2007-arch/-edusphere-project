package kz.aiu.learningplatform.service;

import java.util.List;
import kz.aiu.learningplatform.entity.Enrollment;
import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.entity.LessonProgress;
import kz.aiu.learningplatform.entity.UserAccount;
import kz.aiu.learningplatform.repository.LessonProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LessonProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final UserAccountService userAccountService;
    private final LessonService lessonService;
    private final EnrollmentService enrollmentService;

    public LessonProgressService(
            LessonProgressRepository lessonProgressRepository,
            UserAccountService userAccountService,
            LessonService lessonService,
            EnrollmentService enrollmentService
    ) {
        this.lessonProgressRepository = lessonProgressRepository;
        this.userAccountService = userAccountService;
        this.lessonService = lessonService;
        this.enrollmentService = enrollmentService;
    }

    @Transactional(readOnly = true)
    public boolean isLessonCompleted(String email, Long lessonId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return lessonProgressRepository.findByUserIdAndLessonId(user.getId(), lessonId)
                .map(LessonProgress::isCompleted)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<Long> findCompletedLessonIds(String email, Long courseId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        return lessonProgressRepository.findCompletedLessonIds(user.getId(), courseId);
    }

    public boolean completeLesson(String email, Long lessonId) {
        UserAccount user = userAccountService.findRequiredByEmail(email);
        Lesson lesson = lessonService.findLesson(lessonId);
        Enrollment enrollment = enrollmentService.findEnrollment(email, lesson.getCourse().getId());

        LessonProgress progress = lessonProgressRepository.findByUserIdAndLessonId(user.getId(), lessonId)
                .orElseGet(() -> lessonProgressRepository.save(new LessonProgress(user, lesson, false)));

        if (progress.isCompleted()) {
            return false;
        }

        progress.markCompleted();

        long completedLessons = lessonProgressRepository.countByUserIdAndLessonCourseIdAndCompletedTrue(
                user.getId(),
                lesson.getCourse().getId()
        );
        int totalLessons = lesson.getCourse().getLessons().size();
        int percent = totalLessons == 0 ? 0 : Math.round((completedLessons * 100.0f) / totalLessons);
        enrollment.setProgressPercent(percent);

        return true;
    }
}
