package com.shadoww.parserservice.util.parser.selectors;

import com.shadoww.parserservice.util.parser.paragraphprocessor.ParagraphProcessor;
import com.shadoww.parserservice.util.parser.textconvector.TextConvector;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A selector for parsing individual chapters, including titles, text selectors,
 * and processing rules for chapter content.
 */
@Setter
@Getter
public class ChapterSelector extends BaseSelector {
    private List<String> titles = new ArrayList<>();
    private String textSelector;
    private String selector;

    private TextConvector textConvector;
    private ParagraphProcessor paragraphProcessor;

    public void addTitles(String... titles) {
        this.titles.addAll(Arrays.asList(titles));
    }

}