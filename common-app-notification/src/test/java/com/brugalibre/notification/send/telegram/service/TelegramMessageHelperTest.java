package com.brugalibre.notification.send.telegram.service;

import com.brugalibre.notification.api.v1.alerttype.AlertType;
import com.brugalibre.notification.send.common.model.AlertSendInfos;
import com.brugalibre.notification.send.common.model.MessageFormat;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.brugalibre.notification.send.telegram.service.TelegramMessageHelper.MAX_LENGTH;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

class TelegramMessageHelperTest {

   @Test
   void createMessages_textWithTitle() {
      assertThat(createMessages("a < b", "msg", MessageFormat.TEXT), is(List.of("a < b\n\nmsg")));
   }

   @Test
   void createMessages_htmlEscapesTitleOnly() {
      assertThat(createMessages("a < b", "<i>msg</i>", MessageFormat.HTML), is(List.of("<b>a &lt; b</b>\n\n<i>msg</i>")));
   }

   @Test
   void createMessages_withoutTitle() {
      assertThat(createMessages(null, "msg", MessageFormat.TEXT), is(List.of("msg")));
   }

   @Test
   void createMessages_exactlyMaxLengthIsNotSplit() {
      String msg = "a".repeat(MAX_LENGTH);
      assertThat(createMessages(null, msg, MessageFormat.TEXT), is(List.of(msg)));
   }

   @Test
   void createMessages_splitsAtEmptyLineFirst() {
      String block1 = "a".repeat(2000) + "\n" + "b".repeat(1000);
      String block2 = "c".repeat(2000) + "\n" + "d".repeat(1000);
      assertThat(createMessages(null, block1 + "\n\n" + block2, MessageFormat.TEXT), is(List.of(block1, block2)));
   }

   @Test
   void createMessages_splitsAtLineEndWithoutEmptyLine() {
      String line = "a".repeat(3000);
      assertThat(createMessages(null, line + "\n" + line, MessageFormat.TEXT), is(List.of(line, line)));
   }

   @Test
   void createMessages_splitsWithinTooLongLineButNotWithinEmoji() {
      String start = "a".repeat(MAX_LENGTH - 1);
      assertThat(createMessages(null, start + "\uD83D\uDD34b", MessageFormat.TEXT), is(List.of(start, "\uD83D\uDD34b")));
   }

   private static List<String> createMessages(String title, String msg, MessageFormat format) {
      return TelegramMessageHelper.createMessages(new AlertSendInfos(AlertType.TELEGRAM, title, msg, List.of("1"), format));
   }
}
