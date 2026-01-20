package com.brugalibre.common.http.service;

import com.brugalibre.common.http.model.method.HttpMethod;
import com.brugalibre.common.http.model.request.HttpRequest;
import okhttp3.Interceptor;
import okhttp3.Request;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HttpServiceTest {

   @Test
   void callRequestParseAndUnwrap() {
      // Given
      HttpRequest httpRequest = HttpRequest.builder()
              .httpMethod(HttpMethod.POST)
              .url("http://test")
              .jsonBody("body")
              .authorization("auth")
              .headers(Map.of())
              .build();
      Interceptor interceptor = chain -> chain.proceed(chain.request());
      HttpService httpService = new HttpService(0, interceptor);

      // When
      Request request = httpService.buildRequest(httpRequest);

      // Then
      assertThat(request.method()).isEqualTo(HttpMethod.POST.toString());
   }
}