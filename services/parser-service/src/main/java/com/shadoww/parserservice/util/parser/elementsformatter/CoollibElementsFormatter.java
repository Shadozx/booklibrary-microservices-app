package com.shadoww.parserservice.util.parser.elementsformatter;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.Stack;

public class CoollibElementsFormatter implements ElementsFormatter {

    @Override
    public Elements format(Elements elements) {
        Stack<Element> newElements = new Stack<>();
        List<String> tags = List.of("h1", "h2", "h3", "h4", "h5", "h6", "p", "img", "table", "div");

        for (Element element : elements) {
            List<Node> nodes = element.childNodes().stream()
                    .filter(node -> !(node instanceof TextNode && ((TextNode) node).text().isBlank()))
                    .toList();

            Element current = new Element("p");

            for (Node node : nodes) {
                if (node instanceof Element e) {
                    if (e.hasClass("book") || e.hasClass("epigraph") || tags.contains(e.tagName())) {
                        if (e.tagName().equals("p") && e.text().isEmpty() && (current.hasText() || current.childrenSize() > 0)) {
                            newElements.push(current);
                            current = new Element("p");
                        } else {
                            e.select("p:empty").remove();
                            newElements.push(e);
                        }
                    } else {
                        current.append(e.toString());
                    }
                } else if (node instanceof TextNode textNode) {
                    current.append(textNode.text());
                }
            }
            newElements.push(current);
        }

        return new Elements(newElements);
    }
}
