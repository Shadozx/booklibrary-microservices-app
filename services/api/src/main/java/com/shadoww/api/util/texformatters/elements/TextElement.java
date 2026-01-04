package com.shadoww.api.util.texformatters.elements;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Елемент тексту
 *
 * */
public interface TextElement {

    boolean hasType(ElementType type);
    ElementType getType();

    void addAttribute(String key, String value);

    String attr(String key);

    Map<String, String> attributes();

    String html();

    String toJson();
}
