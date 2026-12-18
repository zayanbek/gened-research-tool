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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ApiRequestLoggingFilter extends OncePerRequestFilter {

     private static final Path COLLECTION_FILE = Paths.get(
             "api-requests.postman_collection.json"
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

          try {
               filterChain.doFilter(request, response);
          } finally {
               saveRequest(request);
          }
     }

     private synchronized void saveRequest(HttpServletRequest request)
             throws IOException {

          if (request.getRequestURI().startsWith("/wyvrn")) {
               return;
          }

          Map<String, Object> collection;

          if (Files.exists(COLLECTION_FILE)) {
               collection = objectMapper.readValue(
                       Files.readString(COLLECTION_FILE),
                       Map.class
               );
          } else {
               collection = new LinkedHashMap<>();

               Map<String, Object> info = new LinkedHashMap<>();
               info.put("name", "GenED Researcher Tool API");
               info.put(
                       "schema",
                       "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
               );

               collection.put("info", info);
               collection.put("item", new ArrayList<>());
          }

          @SuppressWarnings("unchecked")
          List<Map<String, Object>> items =
                  (List<Map<String, Object>>) collection.get("item");

          Map<String, Object> item = new LinkedHashMap<>();

          item.put(
                  "name",
                  request.getMethod() + " " + request.getRequestURI()
          );

          Map<String, Object> requestData = new LinkedHashMap<>();
          requestData.put("method", request.getMethod());

          Map<String, Object> url = new LinkedHashMap<>();

          String fullUrl = request.getRequestURL().toString();

          if (request.getQueryString() != null) {
               fullUrl += "?" + request.getQueryString();
          }

          url.put("raw", fullUrl);

          List<Map<String, String>> query = new ArrayList<>();

          request.getParameterMap().forEach((key, values) -> {
               for (String value : values) {
                    Map<String, String> parameter = new LinkedHashMap<>();
                    parameter.put("key", key);
                    parameter.put("value", value);
                    query.add(parameter);
               }
          });

          if (!query.isEmpty()) {
               url.put("query", query);
          }

          requestData.put("url", url);
          item.put("request", requestData);

          items.add(item);

          Files.writeString(
                  COLLECTION_FILE,
                  objectMapper.writerWithDefaultPrettyPrinter()
                          .writeValueAsString(collection),
                  StandardOpenOption.CREATE,
                  StandardOpenOption.TRUNCATE_EXISTING
          );
     }
}