package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.function.Predicate;

public class DivTagProcessor implements TagProcessor {
    private final ParagraphProcessor paragraphProcessor;
    private final TextFormatterProvider textFormatterProvider;
    private final Predicate<Element> condition;

    public DivTagProcessor(ParagraphProcessor paragraphProcessor, TextFormatterProvider textFormatterProvider) {
        this(paragraphProcessor, textFormatterProvider, TagProcessorPredicates.or(TagProcessorPredicates.className("div"), TagProcessorPredicates.className("epigraph")));
    }

    public DivTagProcessor(ParagraphProcessor paragraphProcessor, TextFormatterProvider textFormatterProvider, Predicate<Element> condition) {
        this.paragraphProcessor = paragraphProcessor;
        this.textFormatterProvider = textFormatterProvider;
        this.condition = condition;
    }

    @Override
    public boolean supports(Element element) {
        return condition.test(element);
    }

    @Override
    public TextElements process(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        TextElements elements = new TextElements();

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
                    flushParagraphBuffer(paragraphBuffer, elements);

                    // Обробляємо блочний елемент як окремий блок
                    TextElements childElements = paragraphProcessor.getParagraph(childElement, current, chapterImages);
                    if (childElements != null) {
                        elements.addAll(childElements);
                    }
                }
            }
        }

        // Закінчуємо обробку, якщо в буфері ще щось є
        flushParagraphBuffer(paragraphBuffer, elements);

        return elements;

//        Element paragraph = new Element("p");
//        for(var node : element.childNodes()) {
//
//        }
//
//        if (!element.ownText().isEmpty() && !element.children().isEmpty()) {
//            TextElement parentElement = textFormatterProvider.formatText(new Element(element.tagName()).text(element.ownText()).clearAttributes(), ElementType.Paragraph);
//
//            if (parentElement != null) {
//                elements.add(parentElement);
//            }
//        }
//        for (Element child : element.children()) {
//            TextElements childTextElements = paragraphProcessor.getParagraph(child, current, chapterImages);
//
//            if (childTextElements != null) {
//                elements.addAll(childTextElements);
//            }
//        }
//        if (element.children().isEmpty()) {
//            Element modifiedElement = element.tagName("p").clearAttributes();
//
//            TextElements textElements = paragraphProcessor.getParagraph(modifiedElement, current, chapterImages);
//
//            if(textElements != null) {
//                elements.addAll(textElements);
//            }
//        }
//        return elements;
    }

    private void flushParagraphBuffer(Element paragraphBuffer, TextElements elements) {
        if (!paragraphBuffer.text().isBlank()) {
            TextElement formatted = textFormatterProvider.formatText(paragraphBuffer.clone(), ElementType.Paragraph);
            if (formatted != null) {
                elements.add(formatted);
            }
            paragraphBuffer.empty(); // очищаємо буфер
        }
    }

    private boolean isInlineTag(String tagName) {
        return switch (tagName) {
            case "i", "b", "span", "strong", "em", "a", "u", "small", "sub", "sup", "mark", "code" -> true;
            default -> false;
        };
    }
}
