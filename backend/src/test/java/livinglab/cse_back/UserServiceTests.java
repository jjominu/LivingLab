package livinglab.cse_back;

import com.fasterxml.jackson.databind.ObjectMapper;
import livinglab.cse_back.user.entity.User;
import livinglab.cse_back.user.repository.UserRepository;
import livinglab.cse_back.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class UserServiceTests {
    @Autowired UserService service;
    @Autowired UserRepository users;
    @Autowired ObjectMapper mapper;

    @Test
    void signupCreatesOnlyTheRequestedAccountAndKeepsItsPasswordPrivate() {
        String email = "citizen@example.invalid";
        String password = UUID.randomUUID().toString();
        service.signup("테스트", email, password, User.Role.CITIZEN);

        assertThat(users.count()).isOne();
        User user = users.findByEmail(email).orElseThrow();
        assertThat(new BCryptPasswordEncoder().matches(password, user.getPassword())).isTrue();
        assertThat(mapper.valueToTree(user).has("password")).isFalse();
        assertThat(service.login(email, password).getUser().getId()).isEqualTo(user.getId());
        assertThatThrownBy(() -> service.login(email, UUID.randomUUID().toString()))
                .isInstanceOf(RuntimeException.class).hasMessage("비밀번호가 일치하지 않습니다.");
    }
}
