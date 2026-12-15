package com.brugalibre.notification.send.telegram.service;

import com.brugalibre.notification.api.v1.alerttype.AlertType;
import com.brugalibre.notification.api.v1.model.AlertSendResponse;
import com.brugalibre.notification.api.v1.service.AlertSendException;
import com.brugalibre.notification.config.AlertSendConfig;
import com.brugalibre.notification.send.common.model.AlertSendInfos;
import com.brugalibre.notification.send.common.model.MessageFormat;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TelegramAlertSendServiceImplTest {

   private static final String TOKEN = "123:abc-DEF_4";
   private final List<String> paths = new ArrayList<>();
   private final List<JsonNode> bodies = new ArrayList<>();
   private int status = 200;
   private HttpServer server;

   @BeforeEach
   void startServer() throws IOException {
      server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
      server.createContext("/", exchange -> {
         paths.add(exchange.getRequestURI().toString());
         bodies.add(new ObjectMapper().readTree(exchange.getRequestBody()));
         byte[] answer = "{\"description\":\"chat not found\"}".getBytes();
         exchange.sendResponseHeaders(status, answer.length);
         exchange.getResponseBody().write(answer);
         exchange.close();
      });
      server.start();
   }

   @AfterEach
   void stopServer() {
      server.stop(0);
   }

   @Test
   void sendAlert_htmlToTwoReceivers() throws AlertSendException {
      int actualStatus = send(TOKEN, "<b>\uD83D\uDD34</b>", MessageFormat.HTML, "1", "2").getStatus();

      assertThat(actualStatus, is(200));
      assertThat(paths, is(List.of("/bot" + TOKEN + "/sendMessage", "/bot" + TOKEN + "/sendMessage")));
      assertThat(bodies.get(0).get("chat_id").asText(), is("1"));
      assertThat(bodies.get(1).get("chat_id").asText(), is("2"));
      assertThat(bodies.get(0).get("text").asText(), is("<b>title</b>\n\n<b>\uD83D\uDD34</b>"));
      assertThat(bodies.get(0).get("parse_mode").asText(), is("HTML"));
      assertThat(bodies.get(0).get("link_preview_options").get("is_disabled").asBoolean(), is(true));
   }

   @Test
   void sendAlert_textHasNoParseMode() throws AlertSendException {
      send(TOKEN, "1 < 2", null, "1");

      assertThat(bodies.get(0).has("parse_mode"), is(false));
      assertThat(bodies.get(0).get("text").asText(), is("title\n\n1 < 2"));
   }

   @Test
   void sendAlert_errorOfTelegramIsReportedWithoutToken() {
      status = 400;

      AlertSendException actual = assertThrows(AlertSendException.class, () -> send(TOKEN, "msg", null, "1"));

      assertThat(actual.getMessage(), containsString("400"));
      assertThat(actual.getMessage(), containsString("chat not found"));
      assertThat(actual.getMessage(), not(containsString(TOKEN)));
   }

   @Test
   void sendAlert_missingToken() {
      AlertSendException actual = assertThrows(AlertSendException.class, () -> send("", "msg", null, "1"));

      assertThat(actual.getMessage(), containsString("No token"));
      assertThat(bodies.isEmpty(), is(true));
   }

   @Test
   void sendAlert_namedBot() throws AlertSendException {
      AlertSendConfig alertSendConfig = new AlertSendConfig();
      alertSendConfig.setTelegramApiKeyProvider(TOKEN::toCharArray);
      alertSendConfig.setTelegramBotTokenProvider("trivy", "456:trivy"::toCharArray);

      send(alertSendConfig, "trivy");
      send(alertSendConfig, " Trivy ");

      assertThat(paths, is(List.of("/bot456:trivy/sendMessage", "/bot456:trivy/sendMessage")));
   }

   @Test
   void sendAlert_withoutBotUsesDefaultBot() throws AlertSendException {
      AlertSendConfig alertSendConfig = new AlertSendConfig();
      alertSendConfig.setTelegramApiKeyProvider(TOKEN::toCharArray);
      alertSendConfig.setTelegramBotTokenProvider("trivy", "456:trivy"::toCharArray);

      send(alertSendConfig, null);
      send(alertSendConfig, "");

      assertThat(paths, is(List.of("/bot" + TOKEN + "/sendMessage", "/bot" + TOKEN + "/sendMessage")));
   }

   @Test
   void sendAlert_unknownBotIsNotReplacedByDefaultBot() {
      AlertSendConfig alertSendConfig = new AlertSendConfig();
      alertSendConfig.setTelegramApiKeyProvider(TOKEN::toCharArray);
      alertSendConfig.setTelegramBotTokenProvider("trivy", "456:trivy"::toCharArray);

      AlertSendException actual = assertThrows(AlertSendException.class, () -> send(alertSendConfig, "wud"));

      assertThat(actual.getMessage(), containsString("Unknown telegram bot 'wud', configured bots: [default, trivy]"));
      assertThat(bodies.isEmpty(), is(true));
   }

   @Test
   void sendAlert_noBotConfigured() {
      AlertSendException actual = assertThrows(AlertSendException.class, () -> send(new AlertSendConfig(), null));

      assertThat(actual.getMessage(), containsString("Unknown telegram bot 'default', configured bots: []"));
   }

   private AlertSendResponse send(AlertSendConfig alertSendConfig, String bot) throws AlertSendException {
      return createService().sendAlert(alertSendConfig, new AlertSendInfos(AlertType.TELEGRAM, "title", "msg", List.of("1"), null, bot));
   }

   private AlertSendResponse send(String token, String msg, MessageFormat format, String... receivers) throws AlertSendException {
      AlertSendConfig alertSendConfig = new AlertSendConfig();
      alertSendConfig.setTelegramApiKeyProvider(token::toCharArray);
      return createService()
              .sendAlert(alertSendConfig, new AlertSendInfos(AlertType.TELEGRAM, "title", msg, List.of(receivers), format));
   }

   private TelegramAlertSendServiceImpl createService() {
      return new TelegramAlertSendServiceImpl("http://localhost:" + server.getAddress().getPort());
   }
}
