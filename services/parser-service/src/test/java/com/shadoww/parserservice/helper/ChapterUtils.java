package com.shadoww.parserservice.helper;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shadoww.api.util.texformatters.TextFormatter;
import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.parserservice.util.instances.BookInstance;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

public class ChapterUtils {

    public static final String BASE_PATH = "src/test/resources/test_pages/";

    @Setter
    @Getter
    public static class JsonChapterInstance implements Serializable {
        private String title;

        private List<String> texts;

        private int chapterNumber;
    }

    public static void saveBookInstanceToJson(String fileName, List<ChapterInstance> chapters) {


        List<JsonChapterInstance> jsonChapterInstances = chapters.stream().map(c->{
                JsonChapterInstance chapterInstance = new JsonChapterInstance();
                chapterInstance.setTitle(c.getTitle());
//                chapterInstance.setTexts(c.getTextElements().getElements().stream().map(TextElement::toPatternText).toList());
                chapterInstance.setChapterNumber(c.getChapterNumber());

                return chapterInstance;
            }).toList();
        ObjectMapper objectMapper = new ObjectMapper();

        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            // Serialize to JSON
            System.out.println(fileName);
            objectMapper.writeValue(new File(BASE_PATH + fileName + ".json"), jsonChapterInstances);
            System.out.println("✅ Chapters saved successfully to: " + fileName + ".json");
        } catch (IOException e) {
            System.out.println("Saving error message:" + e.getMessage());
            throw new RuntimeException("Error saving book to JSON", e);
        }
    }
}
