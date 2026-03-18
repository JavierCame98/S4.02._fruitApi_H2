package cat.itacademy.s04.t02.n01.fruit_api_h2.controller;

import cat.itacademy.s04.t02.n01.fruit_api_h2.service.FruitService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fruits")
public class FruitController {

    private final FruitService fruitService;

    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }


}
