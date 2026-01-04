package com.shadoww.parserservice.util.parser.paragraphprocessor;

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
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;

import java.util.List;
import java.util.Stack;

public class CoolLibParagraphProcessor implements ParagraphProcessor {

    private final List<TagProcessor> processors;

    public CoolLibParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public CoolLibParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.processors = new TagProcessorFactory().createProcessors("coollib", imageProcessor, textFormatterProvider, this);
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        return processors.stream()
                .filter(p -> p.supports(element))
                .findFirst()
                .map(p -> p.process(element, current, chapterImages))
                .orElse(new TextElements());
    }

//    private final ImageProcessor imageProcessor;
//
//    private final TextFormatterProvider textFormatterProvider;
//
//    public CoolLibParagraphProcessor() {
//        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
//    }
//
//    public CoolLibParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
//        this.imageProcessor = imageProcessor;
//        this.textFormatterProvider = textFormatterProvider;
//    }
//
//    @Override
//    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
//        if (element.tagName().equals("p")) {
//            Elements images = element.select("img");
//            if (images.isEmpty()) {
//                if (!element.html().trim().isEmpty()) {
//                    return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Paragraph)));
//                }
//                return new TextElements();
//            } else {
//                TextElements textElements = new TextElements();
//                for (Element img : images) {
//                    textElements.addAll(imageProcessor.processImage(img, current, chapterImages));
//                }
//                return textElements;
//            }
//        } else if (element.hasClass("book")) {
//            return new TextElements(List.of(ParserHelper.formatText(element, ElementType.Paragraph)));
//        } else if (element.tagName().equals("div") || element.hasClass("epigraph")) {
//            TextElements elements = new TextElements();
//            if (!element.ownText().isEmpty() && !element.children().isEmpty()) {
//                elements.add(textFormatterProvider.formatText(new Element(element.tagName()).text(element.ownText()), ElementType.Paragraph));
//            }
//            for (Element child : element.children()) {
//                elements.addAll(getParagraph(child, current, chapterImages));
//            }
//            if (element.children().isEmpty()) {
//                Element modifiedElement = element.tagName("p").removeAttr("class");
//                elements.addAll(getParagraph(modifiedElement, current, chapterImages));
//            }
//            return elements;
//        } else if (element.tagName().equals("img")) {
//            return imageProcessor.processImage(element, current, chapterImages);
//        } else if (element.tagName().equals("table")) {
//            TextElements textElements = new TextElements();
//            for (Element td : element.select("td")) {
//                textElements.add(textFormatterProvider.formatText(td, ElementType.Paragraph));
//            }
//            return textElements;
//        }
//        return new TextElements(List.of(textFormatterProvider.formatText(element, ElementType.Other)));
//    }

}