package com.brugalibre.notification.send.telegram.service;

import com.brugalibre.notification.api.v1.model.AlertSendResponse;
import com.brugalibre.notification.api.v1.service.AlertSendException;
import com.brugalibre.notification.api.v1.service.AlertSendService;
import com.brugalibre.notification.config.AlertSendConfig;
import com.brugalibre.notification.send.common.model.AlertSendInfos;
import com.brugalibre.notification.send.common.model.CommonAlertSendResponse;
import com.brugalibre.notification.send.common.model.MessageFormat;
import com.brugalibre.util.file.json.JsonUtil;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Sends messages with a Telegram bot, the receivers are the chat ids
 */
public class TelegramAlertSendServiceImpl implements AlertSendService {

   private static final Logger LOG = LoggerFactory.getLogger(TelegramAlertSendServiceImpl.class);
   private static final String TELEGRAM_URL = "https://api.telegram.org";
   // Telegram allows about one message per second and chat
   private static final long PAUSE_BETWEEN_MESSAGES_MS = 1000;
   private final String telegramUrl;

   public TelegramAlertSendServiceImpl() {
      this(TELEGRAM_URL);
   }

   /**
    * Constructor for testing purpose
    *
    * @param telegramUrl the base url of the Telegram api
    */
   TelegramAlertSendServiceImpl(String telegramUrl) {
      this.telegramUrl = telegramUrl;
   }

   @Override
   public AlertSendResponse sendAlert(AlertSendConfig alertSendConfig, AlertSendInfos alertSendInfos) throws AlertSendException {
      List<String> messages = TelegramMessageHelper.createMessages(alertSendInfos);
      String bot = getBot(alertSendInfos);
      LOG.info("Sending {} telegram message(s) with bot '{}' to {} receiver(s)", messages.size(), bot, alertSendInfos.receivers().size());
      try (Client client = ClientBuilder.newBuilder()
              .connectTimeout(10, TimeUnit.SECONDS)
              .readTimeout(30, TimeUnit.SECONDS)
              .build()) {
         WebTarget target = createTarget(client, alertSendConfig, bot);
         for (String receiver : alertSendInfos.receivers()) {
            sendMessages(target, receiver, messages, alertSendInfos.format());
         }
         return new CommonAlertSendResponse(200, "Ok");
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         throw new AlertSendException(e);
      } catch (Exception e) {
         throw new AlertSendException(e);
      }
   }

   private static String getBot(AlertSendInfos alertSendInfos) {
      String bot = alertSendInfos.bot();
      return bot == null || bot.isBlank() ? AlertSendConfig.DEFAULT_TELEGRAM_BOT : bot.strip();
   }

   private WebTarget createTarget(Client client, AlertSendConfig alertSendConfig, String bot) {
      // no fallback to the default bot, the message would come from the wrong bot unnoticed
      Supplier<char[]> tokenProvider = alertSendConfig.getTelegramBotTokenProvider(bot)
              .orElseThrow(() -> new IllegalStateException("Unknown telegram bot '%s', configured bots: %s"
                      .formatted(bot, alertSendConfig.telegramBotNames())));
      String token = String.valueOf(tokenProvider.get()).strip();
      if (token.isEmpty()) {
         throw new IllegalStateException("No token for the telegram bot '%s' configured".formatted(bot));
      }
      // as template, otherwise an invalid token would be part of the error message
      return client.target(telegramUrl)
              .path("bot{token}/sendMessage")
              .resolveTemplate("token", token);
   }

   private static void sendMessages(WebTarget target, String receiver, List<String> messages, MessageFormat format) throws InterruptedException {
      for (int i = 0; i < messages.size(); i++) {
         if (i > 0) {
            Thread.sleep(PAUSE_BETWEEN_MESSAGES_MS);
         }
         sendMessage(target, createPayload(receiver, messages.get(i), format));
      }
   }

   private static Entity<String> createPayload(String receiver, String message, MessageFormat format) {
      Map<String, Object> payload = new HashMap<>();
      payload.put("chat_id", receiver);
      payload.put("text", message);
      payload.put("link_preview_options", Map.of("is_disabled", true));
      if (format == MessageFormat.HTML) {
         payload.put("parse_mode", "HTML");
      }
      return Entity.json(JsonUtil.createJsonFromObject(payload));
   }

   private static void sendMessage(WebTarget target, Entity<String> payload) {
      try (Response response = target.request(MediaType.APPLICATION_JSON_TYPE).post(payload)) {
         if (response.getStatus() != 200) {
            throw new IllegalStateException("Telegram answered with %s: %s".formatted(response.getStatus(), response.readEntity(String.class)));
         }
      }
   }
}
