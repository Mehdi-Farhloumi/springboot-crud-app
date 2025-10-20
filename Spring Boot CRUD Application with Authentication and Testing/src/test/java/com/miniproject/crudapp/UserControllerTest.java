package com.miniproject.crudapp;

import com.miniproject.crudapp.service.AuthService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.jdbc.core.JdbcTemplate;
import com.miniproject.crudapp.repository.UserRepository;
import com.miniproject.crudapp.repository.ItemRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.mockito.Mock;

import org.springframework.mock.web.MockHttpServletRequest;

@TestPropertySource("/application-test.properties")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@AutoConfigureMockMvc
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserControllerTest {
    public MockHttpServletRequest request;

    @PersistenceContext
    private EntityManager entityManager;

    @Mock
    AuthService authService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Value("${sql.scripts.register.user}")
    private String sqlRegisterUser;
    @Value("${sql.scripts.delete.user}")
    private String sqlDeleteUser;

    @Value("${sql.scripts.create.item}")
    private String sqlAddItem;

    @Value("${sql.scripts.delete.item}")
    private String sqlDeleteItem;

    @BeforeAll
    public void setupDate(){
        jdbc.execute(sqlRegisterUser);
        jdbc.execute(sqlAddItem);
    }
    @Test
    public void userInformationsHttpRequest() throws Exception{
        assertTrue(userRepository.findById(1).isPresent());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/users/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));;

    }
    @Test
    public void registerUserHttpRequest() throws Exception {
        String newUserJson = """
        {
            "identifier": "newuser",
            "email": "newuser@example.com",
            "password": "123456"
        }
        """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/register")
                        .contentType("application/json")
                        .content(newUserJson))
                .andExpect(status().isCreated())
                .andExpect(content().string("User successfully registered"));

        assertTrue(userRepository.existsByEmail("newuser@example.com"));
    }
    @Test
    public void userLoginHttpRequest() throws Exception {
        String loginJson = """
        {
            "identifier": "testuser",
            "password": "123456"
        }
        """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType("application/json")
                        .content(loginJson))
                        .andExpect(status().isAccepted())
                        .andExpect(content().string("Login successful.\nUser id : 1"));
    }



}
