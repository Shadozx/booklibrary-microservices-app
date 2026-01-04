package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import java.util.List;
import java.util.function.Predicate;

public class QuoteTagProcessor implements TagProcessor {
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public QuoteTagProcessor(TextFormatterProvider textFormatterProvider) {
        this(textFormatterProvider, TagProcessorPredicates.tagWithClass("blockquote", "book"));
    }

    public QuoteTagProcessor(TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {

        Element blockquote = new Element("blockquote");

        Element paragraphBuffer = new Element("p");

        for (Node node : element.childNodes()) {
            if (node instanceof org.jsoup.nodes.TextNode textNode) {
                String text = textNode.text();
                if (!text.isBlank()) {
                    paragraphBuffer.appendText(text);
                }
            } else if (node instanceof Element childElement) {
                // Визначаємо, чи це inline чи block
                String tag = childElement.tagName().toLowerCase();

                if (isInlineTag(tag)) {
                    paragraphBuffer.appendChild(childElement.clone());
                } else {
                    // Завершуємо параграф перед обробкою блочного елемента
                    if (paragraphBuffer.childNodeSize() > 0) {
                        blockquote.appendChild(paragraphBuffer.clone());

                        paragraphBuffer = new Element("p");
                    }
//                    blockquote.appendChild(new Element("p").appendChildren(childElement.childNodes()));
                    processChildElement(childElement, paragraphBuffer, blockquote);
                }
            }
        }

        if (paragraphBuffer.childNodeSize() > 0) {
            blockquote.appendChild(paragraphBuffer.clone());
        }

        TextElement textElementQuote = textFormatterProvider.formatText(blockquote, ElementType.Quote);

        return new TextElements(List.of(textElementQuote));
    }

    private void processChildElement(Element childElement, Element paragraphBuffer, Element blockquote) {
        String tag = childElement.tagName().toLowerCase();

        if (isInlineTag(tag)) {
            // Якщо inline – додаємо до поточного параграфу
            paragraphBuffer.appendChild(childElement.clone());
        } else {
            // Якщо блочний – закінчуємо поточний параграф
            if (paragraphBuffer.childNodeSize() > 0) {
                blockquote.appendChild(paragraphBuffer.clone());
            }
            // Створюємо новий параграф для блочного елемента
            Element newParagraph = new Element("p");
            // РЕКУРСІВНО обробляємо його дочірні елементи
            for (Node grandChild : childElement.childNodes()) {
                if (grandChild instanceof Element grandChildElement) {
                    processChildElement(grandChildElement, newParagraph, blockquote);
                } else if (grandChild instanceof org.jsoup.nodes.TextNode textNode) {
                    String text = textNode.text();
                    if (!text.isBlank()) {
                        newParagraph.appendText(text);
                    }
                }
            }
            if (newParagraph.childNodeSize() > 0) {
                blockquote.appendChild(newParagraph);
                // Оновлюємо buffer
                paragraphBuffer.empty();
            }
        }
    }

    private boolean isInlineTag(String tagName) {
        return switch (tagName) {
            case "i", "b", "span", "strong", "em", "a", "u", "small", "sub", "sup", "mark", "code" -> true;
            default -> false;
        };
    }
}