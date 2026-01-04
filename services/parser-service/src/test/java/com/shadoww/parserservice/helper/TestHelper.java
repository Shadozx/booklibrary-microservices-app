package com.shadoww.parserservice.helper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestHelper {


    public static String getCurrentDateString() {
        // Отримуємо поточну дату і час
        LocalDateTime now = LocalDateTime.now();

        // Формат з дефісами
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");

        // Виводимо результат
        return now.format(formatter);
    }
}
