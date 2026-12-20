package com.devops.tp1.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint leger utilise par le pipeline de deploiement : il renvoie la version
 * de l'application contenu dans l'image. Changer la constante VERSION et faire un push
 * permet de prouver que la nouvelle image est bien deployee automatiquement.
 */
@RestController
@RequestMapping("/api")
public class InfoController {

    private static final String VERSION = "1.0.0";

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "application", "ML Model Registry",
                "version", VERSION,
                "database", "H2 en memoire");
    }
}
