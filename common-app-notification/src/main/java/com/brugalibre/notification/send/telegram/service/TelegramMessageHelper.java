package com.brugalibre.notification.send.telegram.service;

import com.brugalibre.notification.send.common.model.AlertSendInfos;
import com.brugalibre.notification.send.common.model.MessageFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates the messages for Telegram, which only accepts texts up to a certain length
 */
public class TelegramMessageHelper {

   static final int MAX_LENGTH = 4096;

   private TelegramMessageHelper() {
      // private
   }

   /**
    * Creates as few messages as possible. A long text is split at an empty line. If there is none, then at the end
    * of a line and only as last resort within a line
    *
    * @param alertSendInfos the {@link AlertSendInfos} with the title and text to send
    * @return the messages in the order they have to be sent
    */
   static List<String> createMessages(AlertSendInfos alertSendInfos) {
      List<String> messages = new ArrayList<>();
      String remaining = createText(alertSendInfos);
      while (remaining.length() > MAX_LENGTH) {
         int end = findEnd(remaining);
         messages.add(remaining.substring(0, end).strip());
         remaining = remaining.substring(end).strip();
      }
      messages.add(remaining);
      return messages;
   }

   private static String createText(AlertSendInfos alertSendInfos) {
      String title = alertSendInfos.title();
      if (title == null || title.isBlank()) {
         return alertSendInfos.msg().strip();
      }
      String titleLine = alertSendInfos.format() == MessageFormat.HTML ? "<b>" + escapeHtml(title) + "</b>" : title;
      return (titleLine + "\n\n" + alertSendInfos.msg()).strip();
   }

   private static int findEnd(String text) {
      for (String separator : List.of("\n\n", "\n")) {
         int end = text.lastIndexOf(separator, MAX_LENGTH);
         if (end > 0) {
            return end;
         }
      }
      // do not cut an emoji into halves
      return Character.isHighSurrogate(text.charAt(MAX_LENGTH - 1)) ? MAX_LENGTH - 1 : MAX_LENGTH;
   }

   private static String escapeHtml(String text) {
      return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
   }
}
