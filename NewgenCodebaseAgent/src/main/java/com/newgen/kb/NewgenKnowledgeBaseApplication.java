package com.newgen.kb;

import com.newgen.kb.cli.KbCli;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class NewgenKnowledgeBaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(NewgenKnowledgeBaseApplication.class, args);
    }

    @Bean
    CommandLineRunner cli(KbCli cli) {
        return args -> {
            if (args.length > 0) {
                cli.run(args);
            }
        };
    }
}
