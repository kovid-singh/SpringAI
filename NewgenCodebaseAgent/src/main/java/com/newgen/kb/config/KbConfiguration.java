package com.newgen.kb.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KbProperties.class)
public class KbConfiguration {

  /**
   * The MCP starter provides its own specially-qualified ObjectMapper, but it does not
   * expose a general-purpose ObjectMapper bean for application services. The KB index
   * needs one for JSONL/index serialization and CLI JSON output.
   */
  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }
}
