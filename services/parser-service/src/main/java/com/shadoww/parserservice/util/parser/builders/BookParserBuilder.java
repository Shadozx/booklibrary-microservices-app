package com.shadoww.parserservice.util.parser.builders;

import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import com.shadoww.parserservice.util.parser.helper.ContentCleaner;
import com.shadoww.parserservice.util.parser.parsers.BookParser;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

@Getter
public class BookParserBuilder {

    private final ParserBuilder parserBuilder;
    private DocumentProvider htmlDocumentProvider;
    private String titleSelector;
    private String descriptionSelector;

    private String scopeSelector;
    private List<String> urlPatterns;
    private List<String> excludedElements;

    private final ContentCleaner contentCleaner;

    public BookParserBuilder(ParserBuilder parserBuilder, DocumentProvider htmlDocumentProvider) {
        this.parserBuilder = parserBuilder;
        this.htmlDocumentProvider = htmlDocumentProvider;
        this.excludedElements = List.of();
        this.contentCleaner = new ContentCleaner();
    }

    public BookParserBuilder(ParserBuilder parserBuilder) {
        this(parserBuilder, new DefaultDocumentProvider());
    }

    public BookParserBuilder title(String titleSelector) {
        this.titleSelector = titleSelector;

        return this;
    }

    public BookParserBuilder withDocumentProvider(DocumentProvider provider) {
        this.htmlDocumentProvider = provider;
        return this;
    }


    public BookParserBuilder description(String descriptionSelector) {
        this.descriptionSelector = (descriptionSelector);

        return this;
    }

    public BookParserBuilder scope(String scope) {
        this.scopeSelector = scope;

        return this;
    }

    public BookParserBuilder urlPatters(List<String> matchers) {
        if (matchers == null || matchers.stream().anyMatch(m -> m == null || m.trim().isEmpty())) {
            throw new IllegalArgumentException("Matchers cannot be null or empty");
        }

        this.urlPatterns = matchers;

        return this;
    }

    public BookParserBuilder excludedElements(List<String> elements) {
        if (elements == null) {
            throw new IllegalArgumentException("Excluded elements cannot be null");
        }
//        this.excludedElements = elements;
        this.contentCleaner.addExcludedElements(elements);
        return this;
    }

    public BookParserBuilder unwrapElements(List<String> elements) {
        if (Objects.isNull(elements) || elements.isEmpty()) {
            throw new IllegalArgumentException("HTML tags to unwrap cannot be null or empty");
        }

        this.contentCleaner.addElementsToUnwrap(elements);

        return this;
    }

    public BookParserBuilder format(ElementsFormatter elementsFormatter) {
        this.contentCleaner.setElementsFormatter(elementsFormatter);

        return this;
    }



    public BookParser build() {
        BookParser parser = new BookParser();

        parser.setTitleSelector(titleSelector);
        parser.setDescriptionSelector(descriptionSelector);
        parser.setDocumentProvider(htmlDocumentProvider);
        parser.setUrlPatterns(urlPatterns);
        parser.setContentCleaner(contentCleaner);
        parser.setScopeSelector(scopeSelector);

        return parser;
    }


    public ParserBuilder and() {
        return this.parserBuilder;
    }
}
