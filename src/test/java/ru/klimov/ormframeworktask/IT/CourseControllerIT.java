package ru.klimov.ormframeworktask.IT;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/clear-database.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(value = "/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class CourseControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void createCourse_ShouldReturnCreatedCourse() throws Exception {
        var requestBuilder = post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "Java Programming",
                          "description": "Comprehensive Java programming course for beginners",
                          "duration": 60,
                          "startDate": "2024-09-01",
                          "teacherId": "6b8bafb0-d42e-48df-9d95-cb6ea18e392b",
                          "categoryId": "4e24ff3a-4100-4abf-9078-5d9af2433c20",
                          "tagIds": [
                            "f5b9dfd2-97aa-4384-ae2a-9245d6ba59bd",
                            "8e9eb525-53f4-48a7-a795-247adbde8428"
                          ]
                        }
                        """);

        mockMvc.perform(requestBuilder)
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.teacherId").value("6b8bafb0-d42e-48df-9d95-cb6ea18e392b"))
                .andExpect(jsonPath("$.categoryId").value("4e24ff3a-4100-4abf-9078-5d9af2433c20"));
    }
}
