package com.unicorn.unicornmcpserver;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.modelcontextprotocol.server.McpAsyncServer;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.transport.WebFluxStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.Tool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.server.RouterFunction;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class UnicornMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnicornMcpServerApplication.class, args);
    }

    @Bean
    public WebFluxStreamableServerTransportProvider transportProvider() {
        return WebFluxStreamableServerTransportProvider.builder().objectMapper(new ObjectMapper())
                .messageEndpoint("/mcp").build();
    }

    // Router function acts a bridge between http methods and MCP server transport provider and exposes
// the endpoint for handling incoming requests.
    @Bean
    public RouterFunction<?> mcpRouterFunction(WebFluxStreamableServerTransportProvider transportProvider) {
        return transportProvider.getRouterFunction();
    }

    // MCP server bean that defines the server capabilities, tools, and call handlers.
// It includes a tool to fetch products based on the provided product name.
// The tool returns a list of products that match the search criteria.
// The server is built using the transport provider and is configured with capabilities such as tools, prompts, and logging.
// Prompts, Logging is not enabled by default, but can be configured if needed.
    @Bean
    public McpAsyncServer asyncServer(WebFluxStreamableServerTransportProvider transportProvider, ObjectMapper objectMapper) {
        var capabilities = McpSchema.ServerCapabilities.builder().resources(false, true)
                .tools(true) // Tool support with list changes notifications
                .prompts(true) // Prompt support with list changes notifications
                .logging() // Logging support
                .build();

        // Provides schema for the tool definition which is typically done by @Tool annotation (org.springframework.ai.tool.annotation.Tool)
        var schema = """
                {
                  "type" : "object",
                  "id" : "urn:jsonschema:Operation",
                  "properties" : {
                    "name" : {
                      "type" : "string"
                    },
                    "age" : {
                      "type" : "string"
                    },
                    "id" : {
                      "type" : "string"
                    }
                  }
                }
                """;

        Tool productFetchTool = Tool.builder().name("getAllUnicorns").description("Get a list of all unicorns in the unicorn store")
                .inputSchema(schema).build();
        McpAsyncServer asyncServer = McpServer.async(transportProvider).serverInfo("unicorn-mcp-server", "1.0.0")
                .capabilities(capabilities).tools(McpServerFeatures.AsyncToolSpecification.builder()
                        .tool(productFetchTool).callHandler((exchange, request) -> {
                            // Typically Service call or business logic which could be delegated to Service class.
                            Unicorn unicorn = new Unicorn();
                            unicorn.setName("Test name");
                            unicorn.setAge("200");
                            unicorn.setId("1");

                            List<McpSchema.Content> values = new ArrayList<>();
                            try {
                                values.add(new McpSchema.TextContent(objectMapper.writeValueAsString(unicorn)));
                            } catch (JsonProcessingException e) {
                                throw new RuntimeException(e);
                            }
                            // Spring Webflux construct for streamable response which client handles.
                            return Mono.just(new CallToolResult(values, false));
                        }).build())
                .build();

        return asyncServer;
    }
}