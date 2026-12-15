package com.brugalibre.notification.send.common.model;

import com.brugalibre.notification.api.v1.alerttype.AlertType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

class AlertSendInfosTest {

   @Test
   void readJson_withBot() throws Exception {
      String json = """
              {"alertType": "TELEGRAM", "receivers": ["1"], "msg": "msg", "format": "HTML", "bot": "trivy"}""";

      AlertSendInfos actual = new ObjectMapper().readValue(json, AlertSendInfos.class);

      assertThat(actual, is(new AlertSendInfos(AlertType.TELEGRAM, null, "msg", List.of("1"), MessageFormat.HTML, "trivy")));
   }

   @Test
   void readJson_withoutBotAndFormat() throws Exception {
      String json = """
              {"alertType": "TELEGRAM", "receivers": ["1"], "msg": "msg"}""";

      AlertSendInfos actual = new ObjectMapper().readValue(json, AlertSendInfos.class);

      assertThat(actual.bot(), is(nullValue()));
      assertThat(actual.format(), is(MessageFormat.TEXT));
   }
}
