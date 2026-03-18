package cat.itacademy.s04.t02.n01.fruit_api_h2.mapper;

import cat.itacademy.s04.t02.n01.fruit_api_h2.model.Fruit;
import cat.itacademy.s04.t02.n01.fruit_api_h2.model.FruitDto;

public class FruitMapper {

    public static Fruit toEntity (FruitDto fruitDto){
        if(fruitDto == null) return null;

        return Fruit.builder()
                .name(fruitDto.name())
                .weightKg(fruitDto.weightKg())
                .build();
    }


    public static FruitDto toDto (Fruit fruit){
        if(fruit == null) return null;

        return new FruitDto(fruit.getId(),fruit.getName(), fruit.getWeightKg());
    }
}
