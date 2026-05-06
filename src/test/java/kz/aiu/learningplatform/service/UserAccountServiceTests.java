package kz.aiu.learningplatform.service;

import kz.aiu.learningplatform.dto.RegistrationRequest;
import kz.aiu.learningplatform.entity.UserAccount;
import kz.aiu.learningplatform.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class UserAccountServiceTests {

    @Autowired
    private UserAccountService userAccountService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Test
    void registerStudentCreatesDatabaseUserAndHashesPassword() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("Новый студент");
        request.setEmail("new.student@example.com");
        request.setPassword("secret123");
        request.setConfirmPassword("secret123");

        UserAccount created = userAccountService.registerStudent(request);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getPasswordHash()).isNotEqualTo("secret123");
        assertThat(userAccountRepository.findByEmailIgnoreCase("new.student@example.com")).isPresent();
    }

    @Test
    void loadUserByUsernameUsesEmailFromDatabase() {
        UserDetails userDetails = userAccountService.loadUserByUsername("admin@platform.local");

        assertThat(userDetails.getUsername()).isEqualTo("admin@platform.local");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .contains("ROLE_ADMIN");
    }

    @Test
    void registerStudentRejectsDuplicateEmail() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("Повтор");
        request.setEmail("student@platform.local");
        request.setPassword("secret123");
        request.setConfirmPassword("secret123");

        assertThatThrownBy(() -> userAccountService.registerStudent(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }
}
