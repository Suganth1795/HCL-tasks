package com.hcl.jwt.controller;

import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/books")
public class ProtectedBooksController {

    @GetMapping
    public Map<String, Object> listBooks(Authentication auth) {
        return Map.of(
                "requestedBy", auth.getName(),
                "books", java.util.List.of("Catalog Item 1", "Catalog Item 2")
        );
    }
}
