package com.example.SistemaChiclayapa.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;

@Controller
public class MenuRestauranteController {
    @GetMapping("/menuRestaurante")
    public String menuRestaurante(HttpSession session, Model model) {
        // Puedes agregar datos al modelo si lo necesitas
        return "menuRestaurante";
    }
}
