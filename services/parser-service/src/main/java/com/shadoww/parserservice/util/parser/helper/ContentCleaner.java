package com.shadoww.parserservice.util.parser.helper;

import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import javax.print.Doc;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A utility class for cleaning and processing HTML elements during parsing.
 * Supports removal, unwrapping, filtering, and formatting of elements.
 */
@Setter
@Getter
public class ContentCleaner {
    private ElementsFormatter elementsFormatter;
    private List<String> excludedElements;
    private List<String> elementsToUnwrap;

    /**
     * Constructs a ContentCleaner with the specified filter and formatter.
     *
     * @param elementsFormatter the formatter for transforming elements, may be null
     */
    public ContentCleaner(ElementsFormatter elementsFormatter) {
        this.elementsFormatter = elementsFormatter;
        this.excludedElements = new ArrayList<>();
        this.elementsToUnwrap = new ArrayList<>();
    }

    public ContentCleaner() {
        this(null);
    }

    /**
     * Adds a single element selector to the list of elements to exclude.
     *
     * @param element the CSS selector of the element to exclude
     */
    public void addExcludedElement(String element) {
        excludedElements.add(element);
    }

    /**
     * Adds multiple element selectors to the list of elements to exclude.
     *
     * @param elements the CSS selectors of the elements to exclude
     */
    public void addExcludedElements(List<String> elements) {
        excludedElements.addAll(elements);
    }

    /**
     * Adds a single element selector to the list of elements to unwrap.
     *
     * @param element the CSS selector of the element to unwrap
     */
    public void addElementToUnwrap(String element) {
        elementsToUnwrap.add(element);
    }

    /**
     * Adds multiple element selectors to the list of elements to unwrap.
     *
     * @param elements the CSS selectors of the elements to unwrap
     */
    public void addElementsToUnwrap(List<String> elements) {
        elementsToUnwrap.addAll(elements);
    }

    /**
     * Removes elements matching the excluded selectors from the provided Elements.
     */
    public void removeExcludedElements(Document document) {

        if(Objects.isNull(excludedElements)) {
            return;
        }

        if (Objects.isNull(document)) {
            return;
        }

        for (String excluded : excludedElements) {
            document.select(excluded).remove();
        }
    }

    /**
     * Unwraps elements matching the unwrap selectors, keeping their content.
     */
    public void unwrapElements(Document document) {

        for (String toUnwrap : elementsToUnwrap) {
            document.select(toUnwrap).unwrap();
        }
    }

    /**
     * Applies formatting to the provided Elements using the ElementsFormatter implementation.
     *
     * @param elements the JSoup Elements to format
     * @return the formatted Elements
     */
    public Elements formatElements(Elements elements) {
        if (elements == null) {
            return new Elements();
        }
        if (elementsFormatter != null) {
            return elementsFormatter.format(elements);
        }
        return elements;
    }

    /**
     * Processes a Document by applying exclusion, unwrapping, filtering, and formatting rules in sequence.
     *
     * @param document the JSoup Document to process
     * @param selector the CSS selector to select elements for processing
     * @return the processed Elements, or an empty Elements collection if input is invalid
     */
    public Elements process(Document document, String selector) {
        if (document == null || selector == null) {
            return new Elements();
        }

        // Select elements
        Elements elements = document.select(selector);

        // Apply operations in sequence
        removeExcludedElements(elements.first().ownerDocument());
        unwrapElements(elements.first().ownerDocument());
        elements = formatElements(elements);

        return elements;
    }

    /**
     * Processes a single Element by applying exclusion, unwrapping, filtering, and formatting rules in sequence.
     *
     * @param element the JSoup Element to process
     * @return the processed Element, or null if input is invalid or filtered out
     */
    public Element processElementChildren(Element element) {
        if (element == null) {
            return null;
        }

        // Wrap element in Elements for consistent processing
        Elements elements = new Elements(element.children());

        // Apply operations in sequence
        removeExcludedElements(element.ownerDocument());
        unwrapElements(element.ownerDocument());
        elements = formatElements(elements);

        // Return the first element or null if empty
        return elements.isEmpty() ? null : elements.get(0);
    }
}