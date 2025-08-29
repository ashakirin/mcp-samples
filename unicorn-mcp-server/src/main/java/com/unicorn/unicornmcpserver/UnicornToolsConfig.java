package com.unicorn.unicornmcpserver;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UnicornToolsConfig {
    @Bean
    public ToolCallbackProvider weatherTools(UnicornService unicornService) {
        return  MethodToolCallbackProvider
                .builder()
                .toolObjects(unicornService)
                .build();
    }
}