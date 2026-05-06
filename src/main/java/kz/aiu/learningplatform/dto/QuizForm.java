package kz.aiu.learningplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class QuizForm {

    @NotBlank(message = "Укажите название теста.")
    @Size(max = 120, message = "Название теста не должно быть длиннее 120 символов.")
    private String title;

    @NotBlank(message = "Укажите описание теста.")
    @Size(max = 1000, message = "Описание теста не должно быть длиннее 1000 символов.")
    private String description;

    @Min(value = 1, message = "Проходной балл должен быть не меньше 1%.")
    @Max(value = 100, message = "Проходной балл не должен превышать 100%.")
    private int passingScorePercent;

    @Min(value = 1, message = "Порядок теста должен быть не меньше 1.")
    private int orderNumber;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPassingScorePercent() {
        return passingScorePercent;
    }

    public void setPassingScorePercent(int passingScorePercent) {
        this.passingScorePercent = passingScorePercent;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }
}
