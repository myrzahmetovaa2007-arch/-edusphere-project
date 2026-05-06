package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAllCourses() {
        return courseRepository.findAllByOrderByTitleAsc();
    }

    public Course findCourse(Long id) {
        return courseRepository.findWithLessonsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }
}
