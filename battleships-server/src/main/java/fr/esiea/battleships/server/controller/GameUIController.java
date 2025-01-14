package fr.esiea.battleships.server.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api")
public class GameUIController {

    @GetMapping("/game-ui")
    public String gameUI() {
        return "index";
    }
}