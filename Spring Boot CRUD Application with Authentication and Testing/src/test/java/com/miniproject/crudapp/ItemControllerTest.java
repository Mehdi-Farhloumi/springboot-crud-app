package com.miniproject.crudapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniproject.crudapp.dto.ItemRequest;
import com.miniproject.crudapp.repository.ItemRepository;
import com.miniproject.crudapp.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;


@TestPropertySource("/application-test.properties")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class ItemControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    private ItemRequest itemRequest;

    @Value("${sql.scripts.register.user}")
    private String sqlRegisterUser;

    @Value("${sql.scripts.delete.user}")
    private String sqlDeleteUser;

    @Value("${sql.scripts.create.item}")
    private String sqlAddItem;

    @Value("${sql.scripts.delete.item}")
    private String sqlDeleteItem;
    @Value("${sql.scripts.reset.item.id}")
    private String sqlResetItem;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    public void setupData() {
        jdbc.execute(sqlRegisterUser);
        jdbc.execute(sqlAddItem);
    }

    @Test
    public void getItemByIdHttpRequest() throws Exception {
        mockMvc.perform(get("/api/items/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Laptop")))
                .andExpect(jsonPath("$.description", is("High performance laptop")));
    }
    @Test
    public void createItemHttpRequest() throws Exception {
        ItemRequest newItem = new ItemRequest("Phone", "Android smartphone", 10, 600.0, 1);

        mockMvc.perform(post("/api/items")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(newItem)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Phone"))
                .andExpect(jsonPath("$.price").value(600.0));

        assertTrue(itemRepository.existsById(2));
    }
    @Test
    public void updateItemHttpRequest() throws Exception {
        ItemRequest updatedItem = new ItemRequest("Updated Laptop", "New description", 8, 1500.0, 1);

        mockMvc.perform(put("/api/items/{id}", 1)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.name").value("Updated Laptop"))
                .andExpect(jsonPath("$.price").value(1500.0));
    }

    @Test
    public void deleteItemHttpRequest() throws Exception {
        mockMvc.perform(delete("/api/items/{id}", 1))
                .andExpect(status().isNoContent())
                .andExpect(content().string("Item deleted successfully with id: 1"));

        assertFalse(itemRepository.findById(1).isPresent());
    }


}
