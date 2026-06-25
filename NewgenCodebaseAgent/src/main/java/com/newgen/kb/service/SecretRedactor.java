package com.newgen.kb.service;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SecretRedactor {
  private static final List<Pattern> PATTERNS = List.of(
      Pattern.compile("(?i)(password|passwd|pwd)\\s*[:=]\\s*[^\\s;,]+"),
      Pattern.compile("(?i)(api[_-]?key|token|secret)\\s*[:=]\\s*[^\\s;,]+"),
      Pattern.compile("(?i)bearer\\s+[A-Za-z0-9._~+/-]{12,}"),
      Pattern.compile("(?i)(jdbc:[^\\s]+|(?:mongodb|redis|amqp)://[^\\s]+)"),
      Pattern.compile("\\beyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\b"),
      Pattern.compile("\\b[A-Za-z0-9+/=_-]{32,}\\b")
  );
  public String redact(String value) {
    if (value == null) return "";
    String out = value;
    for (Pattern pattern : PATTERNS) out = pattern.matcher(out).replaceAll("[REDACTED]");
    return out;
  }
}
