package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.parsers.BookImageParser;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultImageProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.provider.ImageProvider;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public class BookImageParserBuilder {

    private final ParserBuilder parserBuilder;
    private DocumentProvider documentProvider;
    private ImageProvider imageProvider;
    private String imageSelector;

    private List<String> excludedElements;

    public BookImageParserBuilder(ParserBuilder parserBuilder) {
        this.parserBuilder = parserBuilder;
        this.documentProvider = new DefaultDocumentProvider();
        this.imageProvider = new DefaultImageProvider();
        this.excludedElements = List.of();
    }

    public BookImageParserBuilder image(String selector) {
        if (selector == null || selector.trim().isEmpty()) {
            throw new IllegalArgumentException("Image selector cannot be null or empty");
        }
        this.imageSelector = selector;
        return this;
    }


    public BookImageParserBuilder excludedElements(String... selectors) {
        if (selectors == null) {
            throw new IllegalArgumentException("Remove selectors cannot be null");
        }
        this.excludedElements = Arrays.asList(selectors);
        return this;
    }

    public BookImageParserBuilder withDocumentProvider(DocumentProvider provider) {
        this.documentProvider = provider;
        return this;
    }

    public BookImageParserBuilder withImageProvider(ImageProvider provider) {
        this.imageProvider = provider;
        return this;
    }

    public BookImageParser build() {
        BookImageParser parser = new BookImageParser(documentProvider, imageProvider);
        parser.setImageSelector(imageSelector);
        parser.setExcludedElements(excludedElements);
        return parser;
    }

    public ParserBuilder and() {
        return parserBuilder;
    }

}
