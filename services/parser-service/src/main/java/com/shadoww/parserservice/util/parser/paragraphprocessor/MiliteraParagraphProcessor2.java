package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
//import com.shadoww.parserservice.util.parser.parsers.ParserHelper;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;

public class MiliteraParagraphProcessor2 implements ParagraphProcessor {

    private final ImageProcessor imageProcessor;

    private final TextFormatterProvider textFormatterProvider;

    public MiliteraParagraphProcessor2() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public MiliteraParagraphProcessor2(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.imageProcessor = imageProcessor;
        this.textFormatterProvider = textFormatterProvider;
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        if (element.hasClass("book")) {
            if (!element.tagName().equals("p")) {
                TextElements elements = new TextElements();
                Elements children = element.children();
                if (!children.isEmpty()) {
                    for (Element child : children) {
                        TextElements innerElements = getParagraph(child, current, chapterImages);
                        if (innerElements != null) {
//                            elements.addAll(innerElements);
                        }
                    }
                    return elements;
                }
                return null;
            } else {
                return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Paragraph)));
            }
        } else if (element.hasClass("epigraph") || element.tagName().equals("div")) {
            TextElements elements = new TextElements();
            Elements children = element.children();
            if (!children.isEmpty()) {
                for (Element child : children) {
                    TextElements innerElements = getParagraph(child, current, chapterImages);
                    if (innerElements != null) {
//                        elements.addAll(innerElements);
                    }
                }
            } else {
                elements.add(textFormatterProvider.formatText(element, ElementType.Paragraph));
            }
            return elements;
        } else if (element.tagName().equals("img")) {
            return imageProcessor.processImage(element, current, chapterImages);
        }
        return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Other)));
    }
}