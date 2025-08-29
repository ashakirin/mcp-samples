package com.unicorn.unicornmcpserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class UnicornService {
    private static final Logger logger = LoggerFactory.getLogger(UnicornService.class);
    private Map<String, Unicorn> unicornsStorage = new ConcurrentHashMap<>();

    public UnicornService() {
        Unicorn unicorn = new Unicorn();
        unicorn.setName("Test name");
        unicorn.setAge("200");
        unicorn.setId("1");
        unicorn.setType("ancient");
        unicorn.setSize("large");
        unicornsStorage.put(unicorn.getId(), unicorn);
    }


    @Tool(description = "Create a new unicorn in the unicorn store.")
    public Unicorn createUnicorn(Unicorn unicorn) {
        logger.debug("Creating unicorn: {}", unicorn);
        if (unicorn.getId() == null) {
            unicorn.setId(UUID.randomUUID().toString());
        }

        unicornsStorage.put(unicorn.getId(), unicorn);

        logger.debug("Created unicorn with ID: {}", unicorn.getId());
        return unicorn;
    }

    @Tool(description = "Get a list of all unicorns in the unicorn store")
    public List<Unicorn> getAllUnicorns(String... parameters) {
        logger.debug("Retrieving all unicorns");
        List<Unicorn> unicorns = unicornsStorage.values().stream().toList();
        return unicorns;
    }
}
