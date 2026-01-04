package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
//import com.shadoww.parserservice.util.parser.parsers.ParserHelper;
import com.shadoww.parserservice.util.parser.processor.DefaultImageProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultTextFormatterProvider;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessor;
import com.shadoww.parserservice.util.parser.tagprocessors.TagProcessorFactory;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.logging.Logger;

public class FlibustaParagraphProcessor implements ParagraphProcessor {

    private static final Logger log = Logger.getLogger(FlibustaParagraphProcessor.class.getName());

    private final List<TagProcessor> processors;

    private final ImageProcessor imageProcessor;

    private final TextFormatterProvider textFormatterProvider;

    public FlibustaParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }
    public FlibustaParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.imageProcessor = imageProcessor;
        this.textFormatterProvider = textFormatterProvider;

        this.processors = new TagProcessorFactory().createProcessors("flibusta", imageProcessor, textFormatterProvider, this);

    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {

        return processors.stream()
                .filter(p -> p.supports(element))
                .findFirst()
                .map(p -> p.process(element, current, chapterImages))
                .orElseGet(() -> {
                    log.warning("No processor found for element: " + element);
                    return new TextElements();
                });
    }
//    @Override
//    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
//        if (element.tagName().equals("p")) {
//            return new TextElements(List.of(ParserHelper.formatText(element, ElementType.Paragraph)));
//        } else if (element.tagName().equals("blockquote") && element.hasClass("book")) {
//            TextElements textElements = new TextElements();
//            for (Element child : element.children()) {
//                textElements.add(textFormatterProvider.formatText(child.tagName("i").removeAttr("class").text(child.text()), ElementType.Other));
//            }
//            return textElements;
//        } else if (element.hasClass("book") || element.tagName().equals("div") || element.hasClass("epigraph")) {
//            TextElements elements = new TextElements();
//            Elements children = element.children();
//            if (!children.isEmpty()) {
//                for (Element child : children) {
//                    elements.addAll(getParagraph(child, current, chapterImages));
//                }
//            } else {
//                elements.add(ParserHelper.formatText(element, ElementType.Paragraph));
//            }
//            return elements;
//        } else if (element.tagName().equals("img")) {
//            return imageProcessor.processImage(element, current, chapterImages);
//        } else if (element.tagName().equals("table")) {
//            TextElements textElements = new TextElements();
//            for (Element td : element.select("td")) {
//                textElements.add(ParserHelper.formatText(td, ElementType.Paragraph));
//            }
//            return textElements;
//        }
//        TextElement textElement = textFormatterProvider.formatText(element.removeAttr("class"), ElementType.Other);
//        return new TextElements(List.of(textElement));
//    }
}