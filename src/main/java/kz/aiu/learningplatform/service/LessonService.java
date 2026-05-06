package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.repository.LessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public Lesson findLesson(Long id) {
        return lessonRepository.findWithCourseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found: " + id));
    }
}
