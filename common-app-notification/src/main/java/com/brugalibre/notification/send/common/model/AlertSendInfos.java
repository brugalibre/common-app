package com.brugalibre.notification.send.common.model;

import com.brugalibre.notification.api.v1.alerttype.AlertType;

import java.util.List;

/**
 * @param format how the msg has to be interpreted, {@link MessageFormat#TEXT} if missing. Only Telegram supports HTML
 * @param bot    name of the Telegram bot which sends the msg, the default bot if missing. Only used by Telegram
 */
public record AlertSendInfos(AlertType alertType, String title, String msg, List<String> receivers, MessageFormat format,
                             String bot) {

   public AlertSendInfos {
      format = format == null ? MessageFormat.TEXT : format;
   }

   public AlertSendInfos(AlertType alertType, String title, String msg, List<String> receivers, MessageFormat format) {
      this(alertType, title, msg, receivers, format, null);
   }

   public AlertSendInfos(AlertType alertType, String title, String msg, List<String> receivers) {
      this(alertType, title, msg, receivers, MessageFormat.TEXT, null);
   }
}
