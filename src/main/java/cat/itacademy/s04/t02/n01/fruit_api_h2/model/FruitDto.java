package cat.itacademy.s04.t02.n01.fruit_api_h2.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FruitDto (

        Long id,

        @NotBlank(message = "Name is required")
        String name,

        @NotNull (message = "Weight is required")
        @Positive (message = "Weight must be positive")
        Double weightKg
){ }
