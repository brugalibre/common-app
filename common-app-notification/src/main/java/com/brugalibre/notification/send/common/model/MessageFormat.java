package com.brugalibre.notification.send.common.model;

public enum MessageFormat {
   /**
    * The message is sent as it is
    */
   TEXT,

   /**
    * The message contains html tags. Values within the message have to be escaped by the caller
    */
   HTML,
}
