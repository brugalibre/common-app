package com.brugalibre.notification.config;

import com.brugalibre.util.file.yml.YamlService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import static com.brugalibre.notification.config.AlertSendConfig.DEFAULT_TELEGRAM_BOT;

@Service
public class DefaultAlertSendConfigProviderImpl implements AlertSendConfigProvider {

   private static final Logger LOG = LoggerFactory.getLogger(DefaultAlertSendConfigProviderImpl.class);
   private static final String TELEGRAM_BOTS = "application.notification.telegram-bots";
   private final String smsApiKey;
   private final String eMailApiKey;
   private final Map<String, String> telegramBotTokens;
   private final String alertConfigFile;
   private final YamlService yamlService;

   /**
    * @param telegramApiKey token of the default Telegram bot, if there is no bot 'default' in application.notification.telegramBots
    * @param environment    to read the Telegram bots from application.notification.telegramBots (name: token)
    */
   @Autowired
   public DefaultAlertSendConfigProviderImpl(@Value("${application.notification.notificationConfigFile}") String alertConfigFile,
                                             @Value("${application.notification.smsApiKey}") String smsApiKey,
                                             @Value("${application.notification.eMailApiKey}") String eMailApiKey,
                                             @Value("${application.notification.telegramApiKey:}") String telegramApiKey,
                                             Environment environment) {
      this.alertConfigFile = alertConfigFile;
      this.smsApiKey = smsApiKey;
      this.eMailApiKey = eMailApiKey;
      this.telegramBotTokens = readTelegramBotTokens(environment, telegramApiKey);
      this.yamlService = new YamlService();
   }

   @Override
   public AlertSendConfig getAlertSendConfig() {
      AlertSendConfig alertSendConfig = yamlService.readYaml(alertConfigFile, AlertSendConfig.class);
      alertSendConfig.setSmsApiKeyProvider(smsApiKey::toCharArray);
      alertSendConfig.setEMailApiKeyProvider(eMailApiKey::toCharArray);
      telegramBotTokens.forEach((bot, token) -> alertSendConfig.setTelegramBotTokenProvider(bot, token::toCharArray));
      return alertSendConfig;
   }

   static Map<String, String> readTelegramBotTokens(Environment environment, String telegramApiKey) {
      Map<String, String> telegramBotTokens = new TreeMap<>();
      Binder.get(environment)
              .bind(TELEGRAM_BOTS, Bindable.mapOf(String.class, String.class))
              .orElse(Map.of())
              .forEach((bot, token) -> telegramBotTokens.put(bot.toLowerCase(Locale.ROOT), getToken(bot, token)));
      if (!telegramBotTokens.containsKey(DEFAULT_TELEGRAM_BOT) && !telegramApiKey.isBlank()) {
         telegramBotTokens.put(DEFAULT_TELEGRAM_BOT, telegramApiKey.strip());
      }
      LOG.info("Telegram bots: {}", telegramBotTokens.keySet());
      return telegramBotTokens;
   }

   private static String getToken(String bot, String token) {
      // a missing environment variable is not replaced and would be sent as token. Don't stop the application,
      // the other bots and alert types still work
      if (token == null || token.isBlank() || token.contains("${")) {
         LOG.warn("Telegram bot '{}' has no token, check its environment variable", bot);
         return "";
      }
      return token.strip();
   }
}
