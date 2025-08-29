package com.unicorn.unicornspringaiagent;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.netty.channel.ChannelOption;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.util.Scanner;
import java.util.function.Function;

@SpringBootApplication
public class UnicornSpringAiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(UnicornSpringAiAgentApplication.class, args);
    }

//    @Bean
//    public CommandLineRunner cli(ChatClient.Builder chatClientBuilder) {
//        return args -> {
//            var chatClient = chatClientBuilder
//                    .defaultSystem("You are a Unicorn Rentals Agent, expert in all sorts of things related to Unicorns and renting them.")
//                    .build();
//
//            System.out.println("\nI am your Unicorn Rentals assistant.\n");
//            try (Scanner scanner = new Scanner(System.in)) {
//                while (true) {
//                    System.out.print("\nUSER: ");
//                    System.out.println("\nASSISTANT: " +
//                            chatClient.prompt(scanner.nextLine()) // Get the user input
//                                    .call()
//                                    .content());
//                }
//            }
//        };
//    }

}
