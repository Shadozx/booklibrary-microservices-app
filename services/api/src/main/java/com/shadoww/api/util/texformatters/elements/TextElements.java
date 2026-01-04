package com.shadoww.api.util.texformatters.elements;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.shadoww.api.util.texformatters.types.ElementType;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;


/**
 * Массив елементів тексту
 * <p>
 * */
public class TextElements implements Iterable<TextElement> {
    private final List<TextElement> elements;

    public TextElements() {
        this.elements = new ArrayList<>();
    }

    public TextElements(List<TextElement> elements) {
        this.elements = new ArrayList<>(elements);
    }

    public boolean contains(TextElement textElement) {
        return elements.contains(textElement);
    }

    public void add(TextElement element) {
        if (element != null) {
            elements.add(element);
        }
    }

    public void addAll(TextElements textElements) {

        if (textElements != null && !textElements.getElements().isEmpty()) {
            this.elements.addAll(textElements.getElements());
        }
    }

    public TextElement getFirst() {
        return elements.isEmpty() ? null : elements.get(0);
    }

    public TextElement getLast() {
        return elements.isEmpty() ? null : elements.get(elements.size() - 1);
    }

    public TextElement get(int index) {
        if (index < 0 || index >= elements.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + elements.size());
        }
        return elements.get(index);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public void remove(int index) {
        if (index < 0 || index >= elements.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + elements.size());
        }
        elements.remove(index);
    }

    public void set(int index, TextElement element) {
        if (index < 0 || index >= elements.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + elements.size());
        }
        if (element != null) {
            elements.set(index, element);
        }
    }

    public List<TextElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public List<TextElement> findAll(Predicate<TextElement> predicate) {
        List<TextElement> result = new ArrayList<>();
        for (TextElement element : elements) {
            if (predicate.test(element)) {
                result.add(element);
            }
            if (element instanceof ContainerTextElement container) {
                result.addAll(container.getChildren().stream()
                        .filter(predicate)
                        .toList());
                for (TextElement child : container.getChildren()) {
                    if (child instanceof ContainerTextElement) {
                        result.addAll(new TextElements(container.getChildren()).findAll(predicate));
                    }
                }
            }
        }
        return result;
    }

    public List<TextElement> findAllByType(ElementType type) {
        return findAll(e -> e.getType() == type);
    }

    @Override
    public Iterator<TextElement> iterator() {
        return elements.iterator();
    }

    public String toJson() {
//        try {
////            List<String> jsonElements = elements.stream()
////                    .map(TextElement::toJson)
////                    .collect(Collectors.toList());
////            return new ObjectMapper().writeValueAsString(jsonElements);
//            return new ObjectMapper().writeValueAsString(elements);
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to serialize TextElementList to JSON: " + e.getMessage(), e);
//        }

        try {
            List<String> jsonElements = elements.stream()
                    .map(TextElement::toJson)
                    .collect(Collectors.toList());
            return "[" + String.join(",", jsonElements) + "]";
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize TextElements to JSON: " + e.getMessage(), e);
        }
    }

    public String toHtml() {
        StringBuilder html = new StringBuilder();
        for (TextElement element : elements) {
            html.append(element.html());
        }
        return html.toString();
    }

    @Override
    public String toString() {
        System.out.println("All text elements");
        return toJson();
    }
}
