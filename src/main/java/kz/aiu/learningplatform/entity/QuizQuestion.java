package kz.aiu.learningplatform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "quiz_questions")
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String text;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String optionA;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String optionB;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String optionC;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String optionD;

    @Min(1)
    @Max(4)
    @Column(nullable = false)
    private int correctOption;

    @Min(1)
    @Column(nullable = false)
    private int orderNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CourseQuiz quiz;

    protected QuizQuestion() {
    }

    public QuizQuestion(
            String text,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            int correctOption,
            int orderNumber
    ) {
        this.text = text;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.orderNumber = orderNumber;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public int getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(int correctOption) {
        this.correctOption = correctOption;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }

    public CourseQuiz getQuiz() {
        return quiz;
    }

    public void setQuiz(CourseQuiz quiz) {
        this.quiz = quiz;
    }

    public String getOptionByNumber(int optionNumber) {
        return switch (optionNumber) {
            case 1 -> optionA;
            case 2 -> optionB;
            case 3 -> optionC;
            case 4 -> optionD;
            default -> throw new IllegalArgumentException("Unsupported option number: " + optionNumber);
        };
    }
}
