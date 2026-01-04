package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.ImageProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;

public class MiliteraParagraphProcessor1 implements ParagraphProcessor {

    private final ImageProcessor imageProcessor;


    private final TextFormatterProvider textFormatterProvider;

    public MiliteraParagraphProcessor1() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public MiliteraParagraphProcessor1(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.imageProcessor = imageProcessor;
        this.textFormatterProvider = textFormatterProvider;
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        if (element.tagName().equals("p")) {
            return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Paragraph)));
        } else if (element.tagName().equals("div")) {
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
                Element modifiedElement = element.tagName("p").removeAttr("class");
                TextElements textElements = getParagraph(modifiedElement, current, chapterImages);
                if (textElements != null) {
//                    elements.addAll(textElements);
                }
            }
            return elements;
        } else if (element.tagName().equals("img")) {
            return imageProcessor.processImage(element, current, chapterImages);
        } else if (!element.children().isEmpty()) {
            TextElements elements = new TextElements();
            for (Element child : element.children()) {
                TextElements innerElements = getParagraph(child, current, chapterImages);
                if (innerElements != null) {
//                    elements.addAll(innerElements);
                }
            }
            return elements;
        }
        return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Paragraph)));
    }
}