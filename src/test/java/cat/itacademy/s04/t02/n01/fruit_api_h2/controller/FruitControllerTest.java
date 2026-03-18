package cat.itacademy.s04.t02.n01.fruit_api_h2.controller;

import cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions.FruitAlreadyExistsException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions.FruitNotFoundException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions.GlobalExceptionHandler;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.FruitDto;
import cat.itacademy.s04.t02.n01.fruit_api_h2.service.FruitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FruitController.class)
@Import(GlobalExceptionHandler.class)
class FruitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FruitService fruitService;

    private FruitDto validFruitDto;
    private FruitDto createdFruitDto;

    @BeforeEach
    void setUp() {
        validFruitDto = new FruitDto(null, "Apple", 1.5);
        createdFruitDto = new FruitDto(1L, "Apple", 1.5);
    }

    @Nested
    @DisplayName("POST /fruits")
    class CreateFruit {

        @Test
        @DisplayName("Should return 201 Created when fruit is valid")
        void createFruit_Success() throws Exception {
            when(fruitService.createFruit(any(FruitDto.class))).thenReturn(createdFruitDto);

            mockMvc.perform(post("/fruits")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validFruitDto)))
                    .andExpect(status().isCreated())
                    .andExpect(header().exists("Location"))
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Apple"))
                    .andExpect(jsonPath("$.weightKg").value(1.5));

            verify(fruitService, times(1)).createFruit(any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 400 Bad Request when name is blank")
        void createFruit_InvalidName() throws Exception {
            FruitDto invalidDto = new FruitDto(null, "", 1.5);

            mockMvc.perform(post("/fruits")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.errors.name").exists());

            verify(fruitService, never()).createFruit(any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 400 Bad Request when weight is null")
        void createFruit_NullWeight() throws Exception {
            FruitDto invalidDto = new FruitDto(null, "Apple", null);

            mockMvc.perform(post("/fruits")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));

            verify(fruitService, never()).createFruit(any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 400 Bad Request when weight is negative")
        void createFruit_NegativeWeight() throws Exception {
            FruitDto invalidDto = new FruitDto(null, "Apple", -1.0);

            mockMvc.perform(post("/fruits")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));

            verify(fruitService, never()).createFruit(any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 409 Conflict when fruit already exists")
        void createFruit_AlreadyExists() throws Exception {
            when(fruitService.createFruit(any(FruitDto.class)))
                    .thenThrow(new FruitAlreadyExistsException("Fruit Apple already exists"));

            mockMvc.perform(post("/fruits")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validFruitDto)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409));
        }
    }

    @Nested
    @DisplayName("GET /fruits/getAll")
    class GetAllFruits {

        @Test
        @DisplayName("Should return 200 OK with empty list")
        void getAllFruits_Empty() throws Exception {
            when(fruitService.getAll()).thenReturn(List.of());

            mockMvc.perform(get("/fruits/getAll"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());

            verify(fruitService, times(1)).getAll();
        }

        @Test
        @DisplayName("Should return 200 OK with list of fruits")
        void getAllFruits_WithData() throws Exception {
            List<FruitDto> fruits = List.of(
                    new FruitDto(1L, "Apple", 1.5),
                    new FruitDto(2L, "Banana", 2.0)
            );
            when(fruitService.getAll()).thenReturn(fruits);

            mockMvc.perform(get("/fruits/getAll"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].name").value("Apple"))
                    .andExpect(jsonPath("$[1].name").value("Banana"));

            verify(fruitService, times(1)).getAll();
        }
    }

    @Nested
    @DisplayName("GET /fruits/getOne/{id}")
    class GetFruitById {

        @Test
        @DisplayName("Should return 200 OK when fruit exists")
        void getFruitById_Success() throws Exception {
            when(fruitService.getById(1L)).thenReturn(createdFruitDto);

            mockMvc.perform(get("/fruits/getOne/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Apple"))
                    .andExpect(jsonPath("$.weightKg").value(1.5));

            verify(fruitService, times(1)).getById(1L);
        }

        @Test
        @DisplayName("Should return 404 Not Found when fruit does not exist")
        void getFruitById_NotFound() throws Exception {
            when(fruitService.getById(999L))
                    .thenThrow(new FruitNotFoundException("Not found ID: 999"));

            mockMvc.perform(get("/fruits/getOne/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value("Not found ID: 999"));

            verify(fruitService, times(1)).getById(999L);
        }
    }

    @Nested
    @DisplayName("PUT /fruits/{id}")
    class UpdateFruit {

        @Test
        @DisplayName("Should return 200 OK when fruit is updated")
        void updateFruit_Success() throws Exception {
            FruitDto updatedDto = new FruitDto(1L, "Green Apple", 2.0);
            when(fruitService.updateFruit(eq(1L), any(FruitDto.class))).thenReturn(updatedDto);

            mockMvc.perform(put("/fruits/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updatedDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Green Apple"))
                    .andExpect(jsonPath("$.weightKg").value(2.0));

            verify(fruitService, times(1)).updateFruit(eq(1L), any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 404 Not Found when fruit does not exist")
        void updateFruit_NotFound() throws Exception {
            when(fruitService.updateFruit(eq(999L), any(FruitDto.class)))
                    .thenThrow(new FruitNotFoundException("Cannot update, ID not found: 999"));

            mockMvc.perform(put("/fruits/999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validFruitDto)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));

            verify(fruitService, times(1)).updateFruit(eq(999L), any(FruitDto.class));
        }

        @Test
        @DisplayName("Should return 400 Bad Request when data is invalid")
        void updateFruit_InvalidData() throws Exception {
            FruitDto invalidDto = new FruitDto(1L, "", -1.0);

            mockMvc.perform(put("/fruits/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));

            verify(fruitService, never()).updateFruit(any(), any());
        }
    }

    @Nested
    @DisplayName("DELETE /fruits/{id}")
    class DeleteFruit {

        @Test
        @DisplayName("Should return 204 No Content when fruit is deleted")
        void deleteFruit_Success() throws Exception {
            doNothing().when(fruitService).deleteFruit(1L);

            mockMvc.perform(delete("/fruits/1"))
                    .andExpect(status().isNoContent());

            verify(fruitService, times(1)).deleteFruit(1L);
        }

        @Test
        @DisplayName("Should return 404 Not Found when fruit does not exist")
        void deleteFruit_NotFound() throws Exception {
            doThrow(new FruitNotFoundException("Cannot delete, ID not found: 999"))
                    .when(fruitService).deleteFruit(999L);

            mockMvc.perform(delete("/fruits/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));

            verify(fruitService, times(1)).deleteFruit(999L);
        }
    }
}
