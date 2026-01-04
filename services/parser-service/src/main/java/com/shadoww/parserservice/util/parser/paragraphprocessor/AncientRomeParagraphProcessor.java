package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessor;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessorFactory;
import org.jsoup.nodes.Element;

import java.util.List;

public class AncientRomeParagraphProcessor implements ParagraphProcessor {

    private final List<TagProcessor> processors;

    private final ImageProcessor imageProcessor;

    private final TextFormatterProvider textFormatterProvider;

    public AncientRomeParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public AncientRomeParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.imageProcessor = imageProcessor;
        this.textFormatterProvider = textFormatterProvider;
        this.processors = new TagProcessorFactory().createProcessors("ancientrome", imageProcessor, textFormatterProvider, this);
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {


        return processors.stream()
                .filter(p -> p.supports(element))
                .findFirst()
                .map(p -> {
                    if (element.tagName().equals("h4")) {
                        System.out.println("h4");
                        System.out.println(p);
                    }

                    return p.process(element, current, chapterImages);
                })
                .orElseGet(() -> {
                    System.out.println("No processor found for element: " + element);
                    return new TextElements();
                });
    }


    private TextElements getParagraph1(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {

        TextElements elements = new TextElements();
        StringBuilder aggregatedText = new StringBuilder();


        if (element.tagName().equals("div")) {
            // Якщо елемент є контейнером, обробити його дочірні елементи
            for (var node : element.childNodes()) {
                if (node.toString().equals("")) {
                    continue;
                } else if (node instanceof org.jsoup.nodes.Element childElement) {
                    String tagName = childElement.tagName();

//                    System.out.println(node);
                    if (tagName.equals("p")) {
                        // Додати накопичений текст як новий параграф перед обробкою <p>

                        if (!aggregatedText.isEmpty()) {

                            elements.add(textFormatterProvider.formatText(new org.jsoup.nodes.Element("p").text(aggregatedText.toString().trim()).clearAttributes(), ElementType.Paragraph));
                            aggregatedText.setLength(0);
                        }
                        // Обробити <p>
                        if (!childElement.html().equals("")) {
                            elements.add(textFormatterProvider.formatText(childElement.text(childElement.text().trim()), ElementType.Paragraph));
                        }
                    } else {
                        // Збирати текст із дочірніх елементів, які не є <p>
                        aggregatedText.append(childElement.text());
                    }
                } else if (node instanceof org.jsoup.nodes.TextNode textNode) {
                    // Додати текст із текстових вузлів
                    aggregatedText.append(textNode.text());
                }
            }
        } else if (element.tagName().equals("img")) {
            elements.addAll(imageProcessor.processImage(element, current, chapterImages));
        } else if (element.tagName().equals("table")) {
            if (!element.html().equals("")) {

                elements.addAll(new TextElements(List.of(textFormatterProvider.formatText(element.tagName("i").text(element.text()).clearAttributes(), ElementType.Other))));
            }
        } else {
            // Для інших типів елементів просто додати їх текст
            if (!element.html().equals("")) {
                aggregatedText.append(element.text()).append(" ");
            }
        }

        // Додати зібраний текст, якщо залишився після обробки
        if (aggregatedText.length() > 0) {
            elements.add(textFormatterProvider.formatText(new org.jsoup.nodes.Element("p").text(aggregatedText.toString().trim()), ElementType.Paragraph));
        }

        return elements;
    }
}