package com.brugalibre.notification.config;

import com.brugalibre.notification.api.v1.alerttype.AlertType;
import com.brugalibre.notification.config.email.EMailSendConfig;
import com.brugalibre.notification.config.sms.SmsSendConfig;
import com.brugalibre.util.config.yml.YmlConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

import static java.util.Objects.isNull;

public class AlertSendConfig implements YmlConfig {
   /**
    * The Telegram bot which sends a message if no bot is given
    */
   public static final String DEFAULT_TELEGRAM_BOT = "default";

   private SmsSendConfig smsSendConfig;
   private EMailSendConfig eMailSendConfig;
   // the token of each Telegram bot, by the bot's name in lower case
   private final Map<String, Supplier<char[]>> telegramBotTokenProviders;

   private List<String> onApplicationErrorReceivers;
   private AlertType onApplicationErrorAlertType;

   public AlertSendConfig() {
      this.onApplicationErrorAlertType = AlertType.CLICK_SEND_SMS;
      this.eMailSendConfig = new EMailSendConfig();
      this.smsSendConfig = new SmsSendConfig();
      this.telegramBotTokenProviders = new TreeMap<>();
   }

   public void seteMailSendConfig(EMailSendConfig eMailSendConfig) {
      this.eMailSendConfig = eMailSendConfig;
   }

   public SmsSendConfig getSmsSendConfig() {
      return smsSendConfig;
   }

   public void setSmsSendConfig(SmsSendConfig smsSendConfig) {
      this.smsSendConfig = smsSendConfig;
   }

   public AlertType getOnApplicationErrorAlertType() {
      return onApplicationErrorAlertType;
   }

   public void setOnApplicationErrorAlertType(AlertType onApplicationErrorAlertType) {
      this.onApplicationErrorAlertType = onApplicationErrorAlertType;
   }

   public List<String> getOnApplicationErrorReceivers() {
      if (isNull(onApplicationErrorReceivers)) {
         this.onApplicationErrorReceivers = new ArrayList<>();
      }
      return onApplicationErrorReceivers;
   }

   public void setOnApplicationErrorReceivers(List<String> onApplicationErrorReceivers) {
      this.onApplicationErrorReceivers = onApplicationErrorReceivers;
   }

   public void setSmsApiKeyProvider(Supplier<char[]> smsApiKeyProvider) {
      this.smsSendConfig.setApiKeyProvider(smsApiKeyProvider);
   }

   public void setEMailApiKeyProvider(Supplier<char[]> eMailApiKeyProvider) {
      this.eMailSendConfig.setApiKeyProvider(eMailApiKeyProvider);
   }

   /**
    * Sets the token of the default Telegram bot
    */
   public void setTelegramApiKeyProvider(Supplier<char[]> telegramApiKeyProvider) {
      setTelegramBotTokenProvider(DEFAULT_TELEGRAM_BOT, telegramApiKeyProvider);
   }

   /**
    * @return the token of the default Telegram bot, an empty one if there is none
    */
   public Supplier<char[]> getTelegramApiKeyProvider() {
      return getTelegramBotTokenProvider(DEFAULT_TELEGRAM_BOT).orElse(""::toCharArray);
   }

   /**
    * Sets the token of the Telegram bot with the given name. The name is not case-sensitive
    */
   public void setTelegramBotTokenProvider(String bot, Supplier<char[]> tokenProvider) {
      telegramBotTokenProviders.put(bot.toLowerCase(Locale.ROOT), tokenProvider);
   }

   /**
    * @return the token of the Telegram bot with the given name, empty if no such bot is configured
    */
   public Optional<Supplier<char[]>> getTelegramBotTokenProvider(String bot) {
      return Optional.ofNullable(telegramBotTokenProviders.get(bot.toLowerCase(Locale.ROOT)));
   }

   /**
    * @return the names of all configured Telegram bots, sorted
    */
   public Set<String> telegramBotNames() {
      return telegramBotTokenProviders.keySet();
   }

   public EMailSendConfig getEMailSendConfig() {
      return eMailSendConfig;
   }

   /**
    * @return the very same config instance - no refresh implemented!
    */
   @Override
   public YmlConfig refresh() {
      return this;
   }

   @Override
   public void setConfigFile(String alertSendConfigFile) {
      // unused
   }
}
