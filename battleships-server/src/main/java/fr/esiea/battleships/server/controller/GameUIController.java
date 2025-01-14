package fr.esiea.battleships.server.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GameUIController {

    @GetMapping("/game")
    public String gameUI() {
        return "index";
    }
}