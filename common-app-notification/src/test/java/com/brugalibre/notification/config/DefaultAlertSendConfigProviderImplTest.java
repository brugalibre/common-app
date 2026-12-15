package com.brugalibre.notification.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

class DefaultAlertSendConfigProviderImplTest {

   @Test
   void readTelegramBotTokens_namedBots() {
      StandardEnvironment environment = createEnvironment(Map.of(
              "application.notification.telegramBots.default", "1:default",
              "application.notification.telegramBots.trivy", " 2:trivy ",
              "application.notification.telegramBots.Wud", "3:wud"));

      Map<String, String> actual = DefaultAlertSendConfigProviderImpl.readTelegramBotTokens(environment, "");

      assertThat(actual, is(Map.of("default", "1:default", "trivy", "2:trivy", "wud", "3:wud")));
   }

   @Test
   void readTelegramBotTokens_telegramApiKeyIsDefaultBot() {
      StandardEnvironment environment = createEnvironment(Map.of("application.notification.telegramBots.trivy", "2:trivy"));

      Map<String, String> actual = DefaultAlertSendConfigProviderImpl.readTelegramBotTokens(environment, "1:old");

      assertThat(actual, is(Map.of("default", "1:old", "trivy", "2:trivy")));
   }

   @Test
   void readTelegramBotTokens_defaultBotWinsOverTelegramApiKey() {
      StandardEnvironment environment = createEnvironment(Map.of("application.notification.telegramBots.default", "1:default"));

      Map<String, String> actual = DefaultAlertSendConfigProviderImpl.readTelegramBotTokens(environment, "1:old");

      assertThat(actual, is(Map.of("default", "1:default")));
   }

   @Test
   void readTelegramBotTokens_nothingConfigured() {
      Map<String, String> actual = DefaultAlertSendConfigProviderImpl.readTelegramBotTokens(createEnvironment(Map.of()), "");

      assertThat(actual, is(Map.of()));
   }

   @Test
   void readTelegramBotTokens_tokenFromEnvironmentVariable() {
      StandardEnvironment environment = createEnvironment(Map.of(
              "application.notification.telegramBots.trivy", "${TEST_TRIVY_TOKEN}",
              "application.notification.telegramBots.wud", "${TEST_MISSING_TOKEN}",
              "TEST_TRIVY_TOKEN", "2:trivy"));

      Map<String, String> actual = DefaultAlertSendConfigProviderImpl.readTelegramBotTokens(environment, "");

      // the missing variable leads to an empty token instead of sending '${TEST_MISSING_TOKEN}' to telegram
      assertThat(actual, is(Map.of("trivy", "2:trivy", "wud", "")));
   }

   private static StandardEnvironment createEnvironment(Map<String, Object> properties) {
      StandardEnvironment environment = new StandardEnvironment();
      environment.getPropertySources().addFirst(new MapPropertySource("test", properties));
      return environment;
   }
}
