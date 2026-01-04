package com.shadoww.parserservice.util.parser.tagprocessors;

import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.processor.ImageProcessor;
import com.shadoww.parserservice.util.parser.provider.TextFormatterProvider;

import java.util.List;

public class TagProcessorFactory {
    public List<TagProcessor> createProcessors(String site, ImageProcessor imageProcessor, TextFormatterProvider textFormatterProvider, ParagraphProcessor paragraphProcessor) {
        return switch (site.toLowerCase()) {
            case "1.librebook" -> List.of(
                    new ParagraphTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("p")),
                    new QuoteTagProcessor(textFormatterProvider, TagProcessorPredicates.or(
                            TagProcessorPredicates.className("cite"),
                            TagProcessorPredicates.className("emphasis"),
                            TagProcessorPredicates.className("epigraph"),
                            TagProcessorPredicates.className("poem")
                    )),
                    new DivTagProcessor(paragraphProcessor, textFormatterProvider, TagProcessorPredicates.tag("div")),
                    new ImageTagProcessor(imageProcessor, TagProcessorPredicates.tag("img")),
                    new DefaultTagProcessor(textFormatterProvider)
            );
            case "loveread" -> List.of(
                    new StrongTagProcessor(textFormatterProvider, TagProcessorPredicates.tagWithClass("p", "strong")),
                    new QuoteTagProcessor(textFormatterProvider, TagProcessorPredicates.tagWithClass("div", "em")),
                    new ItalicTagProcessor(textFormatterProvider, TagProcessorPredicates.or(TagProcessorPredicates.tag("i"), TagProcessorPredicates.tag("em"), TagProcessorPredicates.tagWithClass("p", "em"))),
                    new ImageTagProcessor(imageProcessor, TagProcessorPredicates.tag("img")),
                    new DivTagProcessor(paragraphProcessor, textFormatterProvider, TagProcessorPredicates.tag("div")),
                    new ParagraphTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("p")),
                    new DefaultTagProcessor(textFormatterProvider)
            );
            case "flibusta" -> List.of(
                    new ParagraphTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("p")),
                    new QuoteTagProcessor(textFormatterProvider, TagProcessorPredicates.tagWithClass("blockquote", "book")),
                    new DivTagProcessor(paragraphProcessor, textFormatterProvider, TagProcessorPredicates.or(TagProcessorPredicates.tag("div"), TagProcessorPredicates.className("book"), TagProcessorPredicates.className("epigraph"))),
                    new ImageTagProcessor(imageProcessor, TagProcessorPredicates.tag("img")),
                    new TableTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("table")),
                    new DefaultTagProcessor(textFormatterProvider)
            );
            case "coollib" -> List.of(
                    // Processor for <p> with images
                    new ImageParagraphTagProcessor(paragraphProcessor, TagProcessorPredicates.tag("p").and(e -> !e.select("img").isEmpty())),
                    // Processor for <p> without images and non-empty, or elements with class="book"
                    new ParagraphTagProcessor(textFormatterProvider, TagProcessorPredicates.or(
                            TagProcessorPredicates.tag("p").and(e -> e.select("img").isEmpty()).and(e -> !e.html().trim().isEmpty()),
                            TagProcessorPredicates.className("book"))),
                    // Processor for <div> or class="epigraph"
                    new DivTagProcessor(paragraphProcessor, textFormatterProvider, TagProcessorPredicates.or(
                            TagProcessorPredicates.tag("div"),
                            TagProcessorPredicates.className("epigraph")
                    )),
                    new ImageTagProcessor(imageProcessor, TagProcessorPredicates.tag("img")),
                    new TableTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("table")),
                    new DefaultTagProcessor(textFormatterProvider)
            );
            case "ancientrome" -> List.of(
                    new ParagraphTagProcessor(textFormatterProvider),
                    new StrongTagProcessor(textFormatterProvider,
                            TagProcessorPredicates.or(
                                    TagProcessorPredicates.tag("h2"),
                                    TagProcessorPredicates.tag("h3"),
                                    TagProcessorPredicates.tag("h4"),
                                    TagProcessorPredicates.tag("h5"),
                                    TagProcessorPredicates.tag("h6")
                            )
                    ),
                    new ImageTagProcessor(imageProcessor),
                    new QuoteTagProcessor(textFormatterProvider, TagProcessorPredicates.tag("table")),
                    new DefaultTagProcessor(textFormatterProvider)
            );
            default -> List.of(new DefaultTagProcessor(textFormatterProvider));
        };
    }
}