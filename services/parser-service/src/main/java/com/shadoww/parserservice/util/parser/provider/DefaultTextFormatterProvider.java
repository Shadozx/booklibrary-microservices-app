package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.api.util.texformatters.elements.*;
import com.shadoww.api.util.texformatters.types.ElementType;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

public class DefaultTextFormatterProvider implements TextFormatterProvider {

    @Override
    public TextElement formatText(Element element, ElementType type) {
        return createTextElement(element, type);
    }

    private TextElement createTextElement(Element element, ElementType type) {
        TextElement textElement;

        ElementType effectiveType = (type == null || type == ElementType.Other) ? determineType(element) : type;

        switch (effectiveType) {
            case Paragraph -> {
                textElement = new TextElementParagraph();
                processChildNodes(element, textElement);
            }
            case Quote -> {
                textElement = new TextElementQuote();
                processChildNodes(element, textElement);
            }
            case Image -> {
                textElement = new TextElementImage(element.attr("src"));
                if (element.hasAttr("alt")) {
                    textElement.addAttribute("alt", element.attr("alt"));
                }
            }
            case Text -> textElement = new TextElementText(element.text());
            case Styled -> {
                TextElementStyled.Style style = determineStyle(element.tagName());
                textElement = new TextElementStyled(style);
                processChildNodes(element, textElement);
            }
            case Other -> {
                textElement = new TextElementOther();
                processChildNodes(element, textElement);
            }
            default ->
                    throw new IllegalArgumentException("Unsupported element type: " + effectiveType + " for tag: " + element.tagName());
        }

        if (element.hasAttr("class") && textElement instanceof ContainerTextElement) {
            ((ContainerTextElement) textElement).addFlag(element.attr("class"));
        } else if (element.hasAttr("class") && textElement instanceof TextElementImage) {
            ((TextElementImage) textElement).addFlag(element.attr("class"));
        }

        return textElement;
    }

    private ElementType determineType(Element element) {
        return switch (element.tagName().toLowerCase()) {
            case "p" -> ElementType.Paragraph;
            case "blockquote" -> ElementType.Quote;
            case "img" -> ElementType.Image;
            case "i", "em", "b", "strong", "u", "s", "del" -> ElementType.Styled;
            default -> ElementType.Other;
        };
    }

    private TextElementStyled.Style determineStyle(String tagName) {
        return switch (tagName.toLowerCase()) {
            case "b", "strong" -> TextElementStyled.Style.BOLD;
            case "u" -> TextElementStyled.Style.UNDERLINE;
            case "s", "del" -> TextElementStyled.Style.STRIKETHROUGH;
            default -> TextElementStyled.Style.ITALIC;
        };
    }

    private void processChildNodes(Element element, Object parent) {
        if (parent instanceof ContainerTextElement container) {
            for (Node node : element.childNodes()) {
                if (node instanceof TextNode textNode) {
                    String text = textNode.text();//.trim();
                    if (!text.isEmpty()) {
                        container.addChild(new TextElementText(text));
                    }
                } else if (node instanceof Element childElement) {
                    ElementType childType = determineType(childElement);
                    TextElement child = createTextElement(childElement, childType);
                    container.addChild(child);
                }
            }
        } else if (parent instanceof TextElements list) {
            for (Node node : element.childNodes()) {
                if (node instanceof TextNode textNode) {
                    String text = textNode.text().trim();
                    if (!text.isEmpty()) {
                        list.add(new TextElementText(text));
                    }
                } else if (node instanceof Element childElement) {
                    ElementType childType = determineType(childElement);
                    TextElement child = createTextElement(childElement, childType);
                    list.add(child);
                }
            }
        }
    }
}