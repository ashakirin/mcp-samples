package com.unicorn.unicornmcpserver;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UnicornController {
    private final UnicornService unicornService;

    public UnicornController(UnicornService unicornService) {
        this.unicornService = unicornService;
    }

    @PostMapping("/unicorns")
    public Unicorn addUnicorn(@RequestBody Unicorn unicorn) {
        return unicornService.createUnicorn(unicorn);
    }
}




