package com.shadoww.api.util.texformatters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shadoww.api.util.texformatters.elements.*;
import com.shadoww.api.util.texformatters.types.ElementType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TextElementDeserializer {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TextElements deserializeList(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON cannot be null or empty");
        }
        try {
            ArrayNode array = (ArrayNode) objectMapper.readTree(json);
            List<TextElement> elements = new ArrayList<>();
            for (int i = 0; i < array.size(); i++) {
                elements.add(parseElement((ObjectNode) array.get(i)));
            }
            return new TextElements(elements);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON: " + json, e);
        }
    }

    public TextElement deserialize(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON cannot be null or empty");
        }
        try {
            ObjectNode node = (ObjectNode) objectMapper.readTree(json);
            return parseElement(node);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize JSON: " + json, e);
        }
    }

    private TextElement parseElement(ObjectNode node) {
        String typeStr = node.get("type").asText();
        ElementType type;
        try {
            type = ElementType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown element type: " + typeStr);
        }

        Map<String, String> attributes = node.has("attrs") ? objectMapper.convertValue(node.get("attrs"), Map.class) : new HashMap<>();

        TextElement element = createElement(type, attributes);

        if (element instanceof ContainerTextElement && node.has("children")) {
            ArrayNode childrenArray = (ArrayNode) node.get("children");
            for (int i = 0; i < childrenArray.size(); i++) {
                ((ContainerTextElement) element).addChild(parseElement((ObjectNode) childrenArray.get(i)));
            }
        } else if (node.has("children")) {
            throw new IllegalArgumentException("Element type " + type + " does not support children");
        }

        return element;
    }

    private TextElement createElement(ElementType type, Map<String, String> attributes) {
        return switch (type) {
            case Paragraph -> new TextElementParagraph();
            case Quote -> new TextElementQuote(attributes.get("text"), attributes.get("author"));
            case Image -> {
                TextElementImage img = new TextElementImage(attributes.get("filename"));
                if (attributes.containsKey("alt")) img.addAttribute("alt", attributes.get("alt"));
                if (attributes.containsKey("flags")) img.addFlag(attributes.get("flags"));
                yield img;
            }
            case Text -> new TextElementText(attributes.get("text"));
            case Styled -> new TextElementStyled(
                    attributes.get("text"),
                    TextElementStyled.Style.valueOf(attributes.getOrDefault("style", "ITALIC"))
            );
            case Other -> new TextElementOther(attributes.get("text"));
            default -> throw new IllegalArgumentException("Unsupported element type: " + type);
        };
    }
}