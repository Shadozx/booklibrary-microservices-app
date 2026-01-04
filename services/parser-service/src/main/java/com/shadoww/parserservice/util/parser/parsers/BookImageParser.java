package com.shadoww.parserservice.util.parser.parsers;


import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DefaultImageProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.provider.ImageProvider;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.List;


public class BookImageParser {

    @Setter
    private DocumentProvider documentProvider;

    @Setter
    private ImageProvider imageProvider;

    @Getter
    @Setter
    private String imageSelector;


    @Setter
    private List<String> excludedElements;

    public BookImageParser() {
        this(new DefaultDocumentProvider(), new DefaultImageProvider());
    }

    public BookImageParser(DocumentProvider documentProvider, ImageProvider imageProvider) {
        this.imageProvider = imageProvider;
        this.documentProvider = documentProvider;
    }

    public ImageInstance parse(String imageUrl) throws IOException {
        validateUrl(imageUrl);
        Document document = fetchDocument(imageUrl);
        cleanDocument(document);
        return extractImage(document);
    }

    private void validateUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL cannot be null or empty");
        }
    }

    private Document fetchDocument(String imageUrl) throws IOException {
        if (documentProvider == null) {
            throw new IllegalStateException("DocumentProvider is not configured");
        }
        return documentProvider.getDocument(imageUrl);
    }

    private void cleanDocument(Document document) {
        if (excludedElements != null && !excludedElements.isEmpty()) {
            for (String selector : excludedElements) {
                document.select(selector).remove();
            }
        }
    }

    private ImageInstance extractImage(Document document) throws IOException {
        validateSelector();
        Element element = document.select(imageSelector).first();
        if (element == null) {
            throw new IllegalArgumentException("Image element not found using selector: " + imageSelector);
        }

        String imageUrl;
        if (element.tagName().equals("img")) {
            imageUrl = element.absUrl("src");
        } else if (element.tagName().equals("a")) {
            imageUrl = element.absUrl("href");
        } else {
            throw new IllegalArgumentException("Element must be an <img> or <a> tag, found: " + element.tagName());
        }

        if (imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL could not be extracted from element");
        }

        if (imageProvider == null) {
            throw new IllegalStateException("ImageProvider is not configured");
        }
        return imageProvider.parseImage(imageUrl);
    }

    private void validateSelector() {
        if (imageSelector == null || imageSelector.trim().isEmpty()) {
            throw new IllegalStateException("Image selector is not configured");
        }
    }

}
