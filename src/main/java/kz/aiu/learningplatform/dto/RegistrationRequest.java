package kz.aiu.learningplatform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationRequest {

    @NotBlank(message = "Укажите имя.")
    @Size(max = 120, message = "Имя не должно быть длиннее 120 символов.")
    private String name;

    @NotBlank(message = "Укажите email.")
    @Email(message = "Введите корректный email.")
    @Size(max = 190, message = "Email не должен быть длиннее 190 символов.")
    private String email;

    @NotBlank(message = "Укажите пароль.")
    @Size(min = 6, max = 72, message = "Пароль должен содержать от 6 до 72 символов.")
    private String password;

    @NotBlank(message = "Подтвердите пароль.")
    private String confirmPassword;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
