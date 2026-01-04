package com.shadoww.parserservice.util.parser.selectors;

import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.interfaces.FilterElements;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Abstract base class for selectors, providing common functionality for managing chapter links,
 * filtering elements, and excluding specific elements from parsing.
 */
@Setter
@Getter
public abstract class BaseSelector {
    private ChapterLinks chapterLinks;
    private FilterElements filterElements;
    private List<String> excludedElements = new ArrayList<>();

    public void addExcludedElement(String element) {
        excludedElements.add(element);
    }

    public void addExcludedElements(String... elements) {
        excludedElements.addAll(Arrays.asList(elements));
    }
}