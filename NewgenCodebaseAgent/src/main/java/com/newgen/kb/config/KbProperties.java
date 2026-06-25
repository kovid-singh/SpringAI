package com.newgen.kb.config;

import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "newgen.kb")
public record KbProperties(String knowledgeDir, String indexDir) {
  public Path knowledgePath() { return Path.of(knowledgeDir); }
  public Path indexPath() { return Path.of(indexDir); }
}
