package com.shadoww.parserservice.util.parser.paragraphprocessor;

import com.shadoww.api.util.texformatters.elements.TextElements;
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
import java.util.logging.Logger;

public class LibreBookParagraphProcessor implements ParagraphProcessor {

    private static final Logger log = Logger.getLogger(LibreBookParagraphProcessor.class.getName());
    private final List<TagProcessor> processors;

    public LibreBookParagraphProcessor() {
        this(new DefaultImageProcessor(), new DefaultTextFormatterProvider());
    }

    public LibreBookParagraphProcessor(List<TagProcessor> processors) {
        this.processors = processors;
    }

    public LibreBookParagraphProcessor(ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider) {
        this.processors = new TagProcessorFactory().createProcessors("1.librebook", imageProcessor, textFormatterProvider, this);
    }

    @Override
    public TextElements getParagraph(Element element, ChapterInstance current, List<ImageInstance> chapterImages) {
        List<TagProcessor> matching = processors.stream()
                .filter(p -> p.supports(element))
                .toList();

//        if (matching.size() > 1) {
//            log.warning("Multiple processors match element " + element + ": " + matching);
//        }

        return matching.stream()
                .findFirst()
                .map(p -> p.process(element, current, chapterImages))
                .orElseGet(() -> {
                    log.warning("No processor found for element: " + element);
                    return new TextElements();
                });
    }
}