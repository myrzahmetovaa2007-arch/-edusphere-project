package kz.aiu.learningplatform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LessonForm {

    @NotBlank(message = "Укажите название урока.")
    @Size(max = 120, message = "Название урока не должно быть длиннее 120 символов.")
    private String title;

    @NotBlank(message = "Укажите содержание урока.")
    @Size(max = 4000, message = "Содержание урока не должно быть длиннее 4000 символов.")
    private String content;

    @Size(max = 500, message = "Ссылка на видео не должна быть длиннее 500 символов.")
    private String videoUrl;

    @Min(value = 1, message = "Порядок урока должен быть не меньше 1.")
    private int orderNumber;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }
}
