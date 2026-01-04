package com.shadoww.parserservice.util.parser.elementsformatter;

import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;

import java.util.ArrayDeque;
import java.util.Deque;

public class LoveReadBookElementsFormatter implements ElementsFormatter {
    @Override
    public Elements format(Elements elements) {
        Elements newElements = new Elements();

        for (var element : elements) {

            String tagName = element.tagName();

            if (!tagName.equals("div")) {
                newElements.add(element);

                continue;
            }

            if (element.childNodes().isEmpty()) {
                // якщо div порожній, зберігаємо як є
                newElements.add(element);
                continue;
            }

            Element current = new Element("p");
            for (Node node : element.childNodes()) {

                if (node instanceof TextNode textNode && !textNode.isBlank()) {
                    current.append(textNode.text());
                } else if (node instanceof Element child) {

                    if (current.hasText()) {
                        newElements.add(current.clone());

                        current = new Element("p");
                    }

                    newElements.add(process(child));
                }
            }

            if (current.hasText()) {
                newElements.add(current);
            }
        }

        return newElements;
    }

    private Element process(Element childElement) {
        Element div = new Element("div").addClass(childElement.className());

        Element current = new Element("p");

        for (Node node : childElement.childNodes()) {
            if (node instanceof Element element) {

                if(current.hasText()) {
                    div.appendChild(current);
                    current = new Element("p");
                }

                div.appendChild(element);
            } else if (node instanceof TextNode textNode && !textNode.isBlank()) {
                current.append(textNode.text());
            }
        }

        if (current.hasText()) {
            div.appendChild(current);
        }

        return div;
    }
}
