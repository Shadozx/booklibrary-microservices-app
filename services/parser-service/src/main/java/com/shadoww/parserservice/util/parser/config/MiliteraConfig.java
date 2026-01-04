package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class MiliteraConfig {
    public static final String HOST = "militera.lib";
    public static final List<String> BOOK_MATCHERS = List.of("\\/.+\\/.+\\/index\\.html");
    public static final String BOOK_TITLE_SELECTOR = "div.tname";
    public static final String BOOK_DESCRIPTION_SELECTOR = "#annot";
    public static final List<String> CHAPTERS_DELETE_ELEMENTS = List.of("a, sup, br, script, li, small");
    public static final String CHAPTERS_LINKS_SELECTOR = "div.cont a";
    public static final String CHAPTER_SELECTOR_1 = "div.b>*";
    public static final String CHAPTER_TITLE_SELECTOR_1 = "h3";
    public static final String CHAPTER_LINKS_SELECTOR_2 = "#nfor a:matchesOwn(html)";
    public static final String CHAPTER_TITLE_SELECTOR_2 = "h3.book";
    public static final String CHAPTER_SELECTOR_2 = "body>*";
}