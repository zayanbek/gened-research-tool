package com.zayan.gened_researcher_tool.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ApiRequestLoggingFilter extends OncePerRequestFilter {

     private static final Path LOG_FILE = Paths.get(
             "backend/src/main/java/com/zayan/gened_researcher_tool/logging",
             "api-requests.jsonl"
     );

     private final ObjectMapper objectMapper;

     public ApiRequestLoggingFilter(ObjectMapper objectMapper) {
          this.objectMapper = objectMapper;
     }

     @Override
     protected void doFilterInternal(
             HttpServletRequest request,
             HttpServletResponse response,
             FilterChain filterChain
     ) throws ServletException, IOException {

          long start = System.currentTimeMillis();

          try {
               filterChain.doFilter(request, response);
          } finally {
               Map<String, Object> logEntry = new LinkedHashMap<>();

               logEntry.put("method", request.getMethod());
               logEntry.put("url", request.getRequestURL().toString());
               logEntry.put("query", request.getQueryString());
               logEntry.put("status", response.getStatus());
               logEntry.put("durationMs", System.currentTimeMillis() - start);

               String json = objectMapper.writeValueAsString(logEntry);

               Files.createDirectories(LOG_FILE.getParent());

               Files.writeString(
                       LOG_FILE,
                       json + System.lineSeparator(),
                       StandardOpenOption.CREATE,
                       StandardOpenOption.APPEND
               );
          }
     }
}