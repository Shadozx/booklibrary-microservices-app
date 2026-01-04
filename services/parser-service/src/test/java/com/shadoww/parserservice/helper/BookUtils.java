package com.shadoww.parserservice.helper;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shadoww.api.util.texformatters.TextFormatter;
import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.parserservice.util.instances.BookInstance;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class BookUtils {


    @Setter
    @Getter
    public static class JsonBookInstance implements Serializable {
        private String title;
        private String description;

        private int amount;

        private long chapterImagesAmount;
        private List<JsonChapterInstance> chapters;

        // Add more fields to ignore if needed
    }

    @Setter
    @Getter
    public static class JsonChapterInstance implements Serializable {
        private String title;

//        private List<String> text;
        private String text;

        private int chapterNumber;
    }

    public static final String BASE_PATH = "src/test/resources/books/";

    public static void saveBookInstanceToJson(String fileName, BookInstance instance) {

        JsonBookInstance book = new JsonBookInstance();
        book.setTitle(instance.getTitle());
        book.setDescription(instance.getDescription());

        if (Objects.nonNull(instance.getChapters())) {
            book.setAmount(instance.getChapters().size());
            book.setChapterImagesAmount(instance.getChapters().stream().filter(c -> Objects.nonNull(c.getImages())).mapToLong(c -> c.getImages().size()).sum());
            book.setChapters(instance.getChapters().stream().map(c -> {
                JsonChapterInstance chapterInstance = new JsonChapterInstance();
                chapterInstance.setTitle(c.getTitle());
//                chapterInstance.setText(c.getTextElements().stream().map(TextElement::toPatternText).toList());//convect(c.getTextElements()));
//                chapterInstance.setText(c.getTextElements().toPatternText());//convect(c.getTextElements()));
                chapterInstance.setChapterNumber(c.getChapterNumber());

                return chapterInstance;
            }).toList());
        }
        ObjectMapper objectMapper = new ObjectMapper();

        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        // Register the Mixins for all classes
//            objectMapper.addMixIn(BookInstance.class, JsonBookInstance.class);
//            objectMapper.addMixIn(ChapterInstance.class, JsonChapterInstance.class);
//            objectMapper.addMixIn(ImageInstance.class, ImageInstanceMixin.class);

        try {
            // Serialize to JSON
            System.out.println(fileName);
            objectMapper.writeValue(new File(BASE_PATH + fileName + ".json"), book);
            System.out.println("✅ Book saved successfully to: " + fileName + ".json");
        } catch (IOException e) {
            System.out.println("Saving error message:" + e.getMessage());
            throw new RuntimeException("Error saving book to JSON", e);
        }
    }

    public static BookInstance loadBookInstanceFromJson(String fileName) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true);

        try {
            JsonBookInstance jsonBookInstance = objectMapper.readValue(new File(BASE_PATH + fileName + ".json"), JsonBookInstance.class);

            BookInstance instance = new BookInstance();

            instance.setTitle(jsonBookInstance.getTitle());
            instance.setDescription(jsonBookInstance.getDescription());
            instance.setAmount(jsonBookInstance.getAmount());
            instance.setChapters(jsonBookInstance.getChapters().stream().map(c -> {
                ChapterInstance chapterInstance = new ChapterInstance();

                chapterInstance.setTitle(c.getTitle());
//                TextElements textElements = new TextElements();
//
//                c.getText().forEach(e -> textElements.addAll(TextFormatter.parsePatterns(e)));
//                chapterInstance.setTextElements(textElements);
                chapterInstance.setTextElements(TextFormatter.parsePatterns(c.getText()));
                chapterInstance.setChapterNumber(c.getChapterNumber());

                return chapterInstance;
            }).toList());

            return instance;
        } catch (IOException e) {
            System.out.println("Error message:" + e.getMessage());
            throw new RuntimeException("Error loading book from JSON", e);
        }


    }
}

