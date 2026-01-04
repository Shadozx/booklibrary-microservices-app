package com.shadoww.parserservice.util.parser.statistics;

import lombok.Getter;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

import java.util.*;

// Клас для збору статистики парсера

@Getter
public class ChapterParserStatistics {

    private int pagesParsed = 0;
//    private int elementsProcessed = 0;
//    private Map<String, Integer> elementCounts = new TreeMap<>();

    private int nodesProcessed = 0;
    private Map<String, Integer> nodeCounts = new TreeMap<>();
    private int textNodesProcessed = 0;
    private int totalTextLength = 0;


    public void addPageParsed() {
        pagesParsed++;
    }

//    /**
//     * Додає елемент і рекурсивно його дочірні елементи до статистики.
//     */
//    public void addElement(Element el) {
//        elementsProcessed++;
//        addElementRecursive(el);
//    }
//
//    /**
//     * Рекурсивно обробляє елемент і всі його дочірні елементи.
//     */
//    private void addElementRecursive(Element el) {
//        // Отримуємо рядок-ідентифікатор, який включає інформацію про батька (якщо є) і сам елемент.
//        String fullIdentifier = getFullIdentifier(el);
//        elementCounts.put(fullIdentifier, elementCounts.getOrDefault(fullIdentifier, 0) + 1);
//
//
//        // Рекурсивно обходимо всі дочірні елементи
//        for (Element child : el.children()) {
//            addElementRecursive(child);
//        }
//    }

    /**
     * Додає вузол (Node), включаючи текстові вузли, до статистики.
     */
    public void addNode(Node node) {
        nodesProcessed++;
        addNodeRecursive(node);
    }

    /**
     * Рекурсивно обробляє вузол і всі його дочірні вузли.
     */
    private void addNodeRecursive(Node node) {
        String identifier = getFullIdentifier(node);
        nodeCounts.put(identifier, nodeCounts.getOrDefault(identifier, 0) + 1);

        // Обробка текстових вузлів
        if (node instanceof TextNode) {
            textNodesProcessed++;
            totalTextLength += ((TextNode) node).text().length();
        }

        // Рекурсивно обходимо всі дочірні вузли
        for (Node child : node.childNodes()) {
            addNodeRecursive(child);
        }
    }


//    /**
//     * Формує рядок-ідентифікатор у форматі "батько > елемент".
//     * Якщо батьківського елемента немає, повертає лише ідентифікатор поточного елемента.
//     */
//    private String getFullIdentifier(Element el) {
//        Element parent = el.parent();
//        if (parent != null) {
//            return getSimpleIdentifier(parent) + " > " + getSimpleIdentifier(el);
//        } else {
//            return getSimpleIdentifier(el);
//        }
//    }

    /**
     * Формує рядок-ідентифікатор для вузла.
     */
    private String getFullIdentifier(Node node) {
        Node parent = node.parent();
        if (parent != null) {
            return getSimpleIdentifier(parent) + " > " + getSimpleIdentifier(node);
        } else {
            return getSimpleIdentifier(node);
        }
    }


//    /**
//     * Формує простий ідентифікатор елемента у форматі: tag#id.class1.class2.
//     */
//    private String getSimpleIdentifier(Element el) {
//        String identifier = el.tagName();
//        if (el.hasAttr("id") && !el.attr("id").isEmpty()) {
//            identifier += "#" + el.attr("id");
//        }
//        if (el.hasAttr("class") && !el.className().isEmpty()) {
//            List<String> classes = new ArrayList<>(el.classNames());
//            Collections.sort(classes); // Для стабільності порядку
//            identifier += "." + String.join(".", classes);
//
//
//        }
//        if (el.hasAttr("src")) {
//            identifier += "[src=" + el.attr("src") + "]";
//        }
//        return identifier;
//    }

    /**
     * Формує простий ідентифікатор вузла.
     */
    private String getSimpleIdentifier(Node node) {
        if(node == null) {
            throw new IllegalArgumentException("Node cannot be null!");
        }

        if (node instanceof Element el) {
            String identifier = el.tagName();
            if (el.hasAttr("id") && !el.attr("id").isEmpty()) {
                identifier += "#" + el.attr("id");
            }
            if (el.hasAttr("class") && !el.className().isEmpty()) {
                List<String> classes = new ArrayList<>(el.classNames());
                Collections.sort(classes);
                identifier += "." + String.join(".", classes);
            }
            if (el.hasAttr("src")) {
                identifier += "[src=" + el.attr("src") + "]";
            }
            return identifier;
        } else if (node instanceof TextNode textNode) {
//                return "TextNode(\"" + textNode.text().trim() + "\")";
            return "TextNode";
        } else {
            return "Node(" + node.nodeName() + ")";
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ParserStatistics:\n");
        sb.append("Pages parsed: ").append(pagesParsed).append("\n");
//        sb.append("Elements processed: ").append(elementsProcessed).append("\n");
//        sb.append("Element counts:\n");
        sb.append("Nodes processed: ").append(nodesProcessed).append("\n");
        sb.append("Text nodes processed: ").append(textNodesProcessed).append("\n");
        sb.append("Total text length: ").append(totalTextLength).append(" characters\n");
        sb.append("Node counts: {\n");

        nodeCounts.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        sb.append("  \"").append(entry.getKey())
                                .append("\" : ").append(entry.getValue()).append("\n")
                );

        sb.append("}\n");
        return sb.toString();
    }
}

