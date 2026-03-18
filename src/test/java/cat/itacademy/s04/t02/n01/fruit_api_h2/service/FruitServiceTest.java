package cat.itacademy.s04.t02.n01.fruit_api_h2.service;

import cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions.FruitAlreadyExistsException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.exceptions.FruitNotFoundException;
import cat.itacademy.s04.t02.n01.fruit_api_h2.mapper.FruitMapper;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.FruitDto;
import cat.itacademy.s04.t02.n01.fruit_api_h2.repository.FruitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FruitServiceTest {

    @Mock
    private FruitRepository fruitRepository;

    @InjectMocks
    private FruitService fruitService;

    private Fruit fruit;
    private FruitDto fruitDto;
    private FruitDto createdFruitDto;

    @BeforeEach
    void setUp() {
        fruit = new Fruit();
        fruit.setId(1L);
        fruit.setName("Apple");
        fruit.setWeightKg(1.5);

        fruitDto = new FruitDto(null, "Apple", 1.5);
        createdFruitDto = new FruitDto(1L, "Apple", 1.5);
    }

    @Nested
    @DisplayName("createFruit")
    class CreateFruit {

        @Test
        @DisplayName("Should create and return fruit DTO")
        void addFruit_Success() {
            when(fruitRepository.existsByName("Apple")).thenReturn(false);
            when(fruitRepository.save(any(Fruit.class))).thenReturn(fruit);

            FruitDto result = fruitService.createFruit(fruitDto);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.name()).isEqualTo("Apple");
            assertThat(result.weightKg()).isEqualTo(1.5);

            verify(fruitRepository, times(1)).existsByName("Apple");
            verify(fruitRepository, times(1)).save(any(Fruit.class));
        }

        @Test
        @DisplayName("Should throw exception when fruit already exists")
        void addFruit_AlreadyExists() {
            when(fruitRepository.existsByName("Apple")).thenReturn(true);

            assertThatThrownBy(() -> fruitService.createFruit(fruitDto))
                    .isInstanceOf(FruitAlreadyExistsException.class)
                    .hasMessageContaining("Apple");

            verify(fruitRepository, times(1)).existsByName("Apple");
            verify(fruitRepository, never()).save(any(Fruit.class));
        }
    }

    @Nested
    @DisplayName("getAll")
    class GetAllFruits {

        @Test
        @DisplayName("Should return empty list when no fruits")
        void getAllFruits_Empty() {
            when(fruitRepository.findAll()).thenReturn(List.of());

            List<FruitDto> result = fruitService.getAll();

            assertThat(result).isEmpty();
            verify(fruitRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return list of fruits")
        void getAllFruits_WithData() {
            Fruit fruit2 = new Fruit();
            fruit2.setId(2L);
            fruit2.setName("Banana");
            fruit2.setWeightKg(2.0);

            when(fruitRepository.findAll()).thenReturn(List.of(fruit, fruit2));

            List<FruitDto> result = fruitService.getAll();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("Apple");
            assertThat(result.get(1).name()).isEqualTo("Banana");
            verify(fruitRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("getById")
    class GetFruitById {

        @Test
        @DisplayName("Should return fruit when exists")
        void getFruitById_WhenExists() {
            when(fruitRepository.findById(1L)).thenReturn(Optional.of(fruit));

            FruitDto result = fruitService.getById(1L);

            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.name()).isEqualTo("Apple");
            verify(fruitRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should throw exception when fruit not found")
        void getFruitById_WhenNotExists() {
            when(fruitRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> fruitService.getById(999L))
                    .isInstanceOf(FruitNotFoundException.class)
                    .hasMessageContaining("999");

            verify(fruitRepository, times(1)).findById(999L);
        }
    }

    @Nested
    @DisplayName("updateFruit")
    class UpdateFruit {

        @Test
        @DisplayName("Should update and return fruit")
        void updateFruit_Success() {
            FruitDto updateDto = new FruitDto(1L, "Green Apple", 2.0);
            Fruit updatedFruit = new Fruit();
            updatedFruit.setId(1L);
            updatedFruit.setName("Green Apple");
            updatedFruit.setWeightKg(2.0);

            when(fruitRepository.findById(1L)).thenReturn(Optional.of(fruit));
            when(fruitRepository.save(any(Fruit.class))).thenReturn(updatedFruit);

            FruitDto result = fruitService.updateFruit(1L, updateDto);

            assertThat(result).isNotNull();
            assertThat(result.name()).isEqualTo("Green Apple");
            assertThat(result.weightKg()).isEqualTo(2.0);

            verify(fruitRepository, times(1)).findById(1L);
            verify(fruitRepository, times(1)).save(any(Fruit.class));
        }

        @Test
        @DisplayName("Should throw exception when fruit not found")
        void updateFruit_NotFound() {
            when(fruitRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> fruitService.updateFruit(999L, fruitDto))
                    .isInstanceOf(FruitNotFoundException.class)
                    .hasMessageContaining("999");

            verify(fruitRepository, times(1)).findById(999L);
            verify(fruitRepository, never()).save(any(Fruit.class));
        }
    }

    @Nested
    @DisplayName("deleteFruit")
    class DeleteFruit {

        @Test
        @DisplayName("Should delete fruit without errors")
        void deleteFruit_Success() {
            when(fruitRepository.existsById(1L)).thenReturn(true);
            doNothing().when(fruitRepository).deleteById(1L);

            fruitService.deleteFruit(1L);

            verify(fruitRepository, times(1)).existsById(1L);
            verify(fruitRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw exception when fruit not found")
        void deleteFruit_NotFound() {
            when(fruitRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> fruitService.deleteFruit(999L))
                    .isInstanceOf(FruitNotFoundException.class)
                    .hasMessageContaining("999");

            verify(fruitRepository, times(1)).existsById(999L);
            verify(fruitRepository, never()).deleteById(any());
        }
    }
}
