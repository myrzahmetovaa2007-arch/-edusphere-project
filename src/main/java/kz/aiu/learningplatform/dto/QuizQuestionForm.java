package kz.aiu.learningplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class QuizQuestionForm {

    @NotBlank(message = "Укажите текст вопроса.")
    @Size(max = 1000, message = "Текст вопроса не должен быть длиннее 1000 символов.")
    private String text;

    @NotBlank(message = "Укажите вариант A.")
    @Size(max = 255, message = "Вариант A не должен быть длиннее 255 символов.")
    private String optionA;

    @NotBlank(message = "Укажите вариант B.")
    @Size(max = 255, message = "Вариант B не должен быть длиннее 255 символов.")
    private String optionB;

    @NotBlank(message = "Укажите вариант C.")
    @Size(max = 255, message = "Вариант C не должен быть длиннее 255 символов.")
    private String optionC;

    @NotBlank(message = "Укажите вариант D.")
    @Size(max = 255, message = "Вариант D не должен быть длиннее 255 символов.")
    private String optionD;

    @Min(value = 1, message = "Правильный вариант должен быть от 1 до 4.")
    @Max(value = 4, message = "Правильный вариант должен быть от 1 до 4.")
    private int correctOption;

    @Min(value = 1, message = "Порядок вопроса должен быть не меньше 1.")
    private int orderNumber;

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
}
