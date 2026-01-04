package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class CoolLibConfig {
    public static final String HOST = "coollib.net";
    public static final String AUTHOR_BOOKS_SELECTOR = "#abooks > div.boline > a:nth-child(3)";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/a\\/.+";
    public static final String SERIES_BOOKS_SELECTOR = "#abooks > div.boline > a:nth-child(3)";
    public static final String SERIES_BOOKS_MATCHER = "\\/s\\/\\d+";
    public static final List<String> AUTHOR_MATCHERS = List.of("\\/a\\/.+");
    public static final String AUTHOR_NAME_SELECTOR = "div#content h1";
    public static final String SERIES_MATCHER = "\\/s\\/\\d+";
    public static final String SERIES_NAME_SELECTOR = "div#content h1";
    public static final String BOOK_IMAGE_SELECTOR = "#bbookk picture > img";
    public static final List<String> BOOK_MATCHERS = List.of("\\/b\\/.+");
    public static final String BOOK_TITLE_SELECTOR = "div > h1";
    public static final String BOOK_DESCRIPTION_SELECTOR = "#ann p";
    public static final List<String> CHAPTERS_DELETE_ELEMENTS = List.of("ul, li, br, sup, a, script, ins, small");
    public static final String CHAPTER_SELECTOR = "#frd";
    public static final String CHAPTER_TITLE_SELECTOR_1 = "h3.book";
    public static final String CHAPTER_TITLE_SELECTOR_2 = "h3";
    public static final String CHAPTER_TEXT_SELECTOR = "p, img, div, table, div.epigraph";
}