package kz.aiu.learningplatform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CourseForm {

    @NotBlank(message = "Укажите название курса.")
    @Size(max = 120, message = "Название не должно быть длиннее 120 символов.")
    private String title;

    @NotBlank(message = "Укажите описание курса.")
    @Size(max = 1000, message = "Описание не должно быть длиннее 1000 символов.")
    private String description;

    @NotBlank(message = "Укажите уровень курса.")
    @Size(max = 40, message = "Уровень не должен быть длиннее 40 символов.")
    private String level;

    @Min(value = 1, message = "Длительность должна быть не меньше 1 часа.")
    private int durationHours;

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

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }
}
