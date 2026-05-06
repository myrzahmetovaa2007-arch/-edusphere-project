package kz.aiu.learningplatform.config;

import kz.aiu.learningplatform.entity.Course;
import kz.aiu.learningplatform.entity.CourseQuiz;
import kz.aiu.learningplatform.entity.Lesson;
import kz.aiu.learningplatform.entity.QuizQuestion;
import kz.aiu.learningplatform.entity.UserRole;
import kz.aiu.learningplatform.repository.CourseRepository;
import kz.aiu.learningplatform.service.UserAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedCourses(CourseRepository courseRepository) {
        return args -> {
            if (courseRepository.count() > 0) {
                return;
            }

            Course javaBasics = new Course(
                    "Основы Java",
                    "Курс для знакомства с синтаксисом Java, классами, объектами и коллекциями.",
                    "Начальный",
                    12
            );
            javaBasics.addLesson(new Lesson(
                    "Переменные и типы данных",
                    "На этом уроке студент знакомится с примитивными типами, строками и базовыми операциями.",
                    "",
                    1
            ));
            javaBasics.addLesson(new Lesson(
                    "Классы и объекты",
                    "Урок объясняет, как создавать классы, поля, методы и экземпляры объектов.",
                    "",
                    2
            ));
            CourseQuiz javaQuiz = new CourseQuiz(
                    "Проверка по Java",
                    "Короткий тест по основным темам курса.",
                    60,
                    1
            );
            javaQuiz.addQuestion(new QuizQuestion(
                    "Какой тип используют для хранения целых чисел в Java?",
                    "int",
                    "String",
                    "boolean",
                    "LocalDate",
                    1,
                    1
            ));
            javaQuiz.addQuestion(new QuizQuestion(
                    "Что создает оператор new?",
                    "Новый класс",
                    "Новый объект",
                    "Новый пакет",
                    "Новый метод",
                    2,
                    2
            ));
            javaBasics.addQuiz(javaQuiz);

            Course springWeb = new Course(
                    "Spring Boot Web",
                    "Практический курс по созданию веб-приложений на Java с использованием Spring Boot.",
                    "Средний",
                    18
            );
            springWeb.addLesson(new Lesson(
                    "MVC-контроллеры",
                    "Разбираем обработку HTTP-запросов и передачу данных в HTML-шаблоны.",
                    "",
                    1
            ));
            springWeb.addLesson(new Lesson(
                    "Работа с базой данных",
                    "Подключаем JPA-репозитории и сохраняем сущности в базе данных.",
                    "",
                    2
            ));
            CourseQuiz springQuiz = new CourseQuiz(
                    "Тест по Spring Boot",
                    "Проверка знаний по MVC и JPA.",
                    70,
                    1
            );
            springQuiz.addQuestion(new QuizQuestion(
                    "Для чего в Spring MVC нужен контроллер?",
                    "Для хранения паролей",
                    "Для обработки HTTP-запросов",
                    "Для создания SQL-таблиц",
                    "Для настройки Java Home",
                    2,
                    1
            ));
            springWeb.addQuiz(springQuiz);

            Course databases = new Course(
                    "Базы данных для Java-разработчика",
                    "Курс помогает понять таблицы, связи, SQL-запросы и работу приложения с данными.",
                    "Начальный",
                    10
            );
            databases.addLesson(new Lesson(
                    "Таблицы и связи",
                    "На уроке рассматриваются основные типы связей между таблицами.",
                    "",
                    1
            ));

            courseRepository.save(javaBasics);
            courseRepository.save(springWeb);
            courseRepository.save(databases);
        };
    }

    @Bean
    CommandLineRunner seedUsers(UserAccountService userAccountService) {
        return args -> {
            userAccountService.createUserIfMissing("Администратор", "admin@platform.local", "admin123", UserRole.ADMIN);
            userAccountService.createUserIfMissing("Тестовый студент", "student@platform.local", "student123", UserRole.STUDENT);
        };
    }
}
