package com.brugalibre.common.http.model.request;

import com.brugalibre.common.http.model.method.HttpMethod;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class HttpRequest {

   private HttpMethod httpMethod;
   private String jsonBody;
   private Map<String, String> formBody;
   private String url;
   private String authorization;
   private Map<String, String> headers;

   private static final String EMPTY_AUTHORIZATION = "";

   public String getHeaderValueOrDefault(String headerValue, String defaultValue) {
      return headers.getOrDefault(headerValue, defaultValue);
   }
}
