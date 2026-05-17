package by.vladislav.user.integration;

import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.UserDto;
import by.vladislav.user.repository.UserRepository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIntegrationTest extends BaseIntegrationTest {
  
  @Autowired
  private MockMvc mockMvc;

  private ObjectMapper objectMapper = new ObjectMapper()
    .registerModule(new JavaTimeModule());

  @Autowired
  private UserRepository userRepository;

  @BeforeEach
  void cleanDatabase() {
    userRepository.deleteAll();
  }

  @Test
  void shouldCreateUserAndSaveToDatabase() throws Exception {
    UserDto requestDto = new UserDto(
        null, "Ivan", "Ivanov", LocalDate.of(1995, 5, 15),
        "ivan@example.com", true, null, null, null);

    mockMvc.perform(post("/users")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(requestDto)))
        .andExpect(status().is(201))
        .andExpect(jsonPath("$.name").value("Ivan"));

    assertThat(userRepository.findAll()).hasSize(1);
    User savedUser = userRepository.findAll().get(0);
    assertThat(savedUser.getName()).isEqualTo("Ivan");
    assertThat(savedUser.getEmail()).isEqualTo("ivan@example.com");
  }

  @Test
  void shouldGetUserById() throws Exception {
    User user = User.builder()
        .name("Alex")
        .surname("Smith")
        .birthDate(LocalDate.of(2000, 1, 1))
        .email("alex@example.com")
        .isActive(true)
        .build();
    user = userRepository.save(user);

    mockMvc.perform(get("/users/" + user.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Alex"))
        .andExpect(jsonPath("$.email").value("alex@example.com"));
  }
}
