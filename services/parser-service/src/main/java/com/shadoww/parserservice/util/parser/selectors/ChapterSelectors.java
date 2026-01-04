package com.shadoww.parserservice.util.parser.selectors;

import com.shadoww.parserservice.util.parser.interfaces.ChapterSelectorSwitcher;
import com.shadoww.parserservice.util.parser.elementsformatter.ElementsFormatter;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A container for managing multiple ChapterSelector instances and additional
 * configuration for parsing chapters.
 */
@Setter
@Getter
public class ChapterSelectors extends BaseSelector {
    private List<ChapterSelector> selectors = new ArrayList<>();
    private List<String> elementsToUnwrap = new ArrayList<>();
    private ChapterSelectorSwitcher switcher;
    private ElementsFormatter elementsFormatter;

    public void addSelector(ChapterSelector selector) {
        selectors.add(selector);
    }

    public void addSelectors(ChapterSelector... selectors) {
        this.selectors.addAll(Arrays.asList(selectors));
    }

    public void addElementToUnwrap(String element) {
        elementsToUnwrap.add(element);
    }

    public void addElementsToUnwrap(String... elements) {
        elementsToUnwrap.addAll(Arrays.asList(elements));
    }
}