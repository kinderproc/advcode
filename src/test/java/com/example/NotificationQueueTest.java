package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class NotificationQueueTest {
    
    @Test
    void test1() {
         NotificationQueue queue = new NotificationQueue(10);

         Notification notification1 = new Notification("Первая нотификация", System.currentTimeMillis());
         Notification notification2 = new Notification("Вторая нотификация", System.currentTimeMillis());
         Notification notification3 = new Notification("Третья нотификация", System.currentTimeMillis());

         queue.addNotification(notification1);
         queue.addNotification(notification2);
         queue.addNotification(notification3);

         var actual = queue.popNotification(); // "Первая нотификация"
         assertEquals(notification1, actual);
         Notification randomNotification = queue.getRandomNotification();
         assertNotNull(randomNotification);
         assertNotNull(randomNotification.name());
    }
  
}