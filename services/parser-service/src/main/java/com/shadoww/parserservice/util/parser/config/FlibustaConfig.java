package com.shadoww.parserservice.util.parser.config;


import java.util.List;

public class FlibustaConfig {
    public static final String HOST = "flibusta.site";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/a\\/\\d+";
    public static final String AUTHOR_BOOKS_SELECTOR = "#main > form > a[href^=\"/b/\"]";
    public static final String AUTHOR_BOOKS_DELETE_ELEMENTS = "a[href^=\"/a/\"], a[href$=\"/read\"], a[href$=\"/download\"], a[href$=\"/epub\"], a[href$=\"/mobi\"], a[href$=\"/fb2\"], a[href$=\"/pdf\"], a[href$=\"/html\"], img";
    public static final String SERIES_BOOKS_MATCHER = "\\/s\\/\\d+";
    public static final String SERIES_BOOKS_SELECTOR = "#main > a[href^=\"/b/\"]";
    public static final String SERIES_BOOKS_DELETE_ELEMENTS = "a[href^=\"/a/\"], a[href$=\"/read\"], a[href$=\"/download\"], a[href$=\"/epub\"], a[href$=\"/mobi\"], a[href$=\"/fb2\"], a[href$=\"/pdf\"], a[href$=\"/html\"], img";
    public static final List<String> AUTHOR_MATCHERS = List.of("\\/a\\/\\d+");
    public static final String AUTHOR_NAME_SELECTOR = "h1.title";
    public static final String AUTHOR_BIOGRAPHY_SELECTOR = "div#divabio > p";
    public static final List<String> AUTHOR_EXCLUDED_ELEMENTS = List.of("img");
    public static final String SERIES_MATCHER = "\\/s\\/\\d+";
    public static final String SERIES_NAME_SELECTOR = "h1.title";
    public static final String BOOK_IMAGE_SELECTOR = "#main > img";
    public static final List<String> BOOK_MATCHERS = List.of("\\/b\\/\\d+");
    public static final String BOOK_TITLE_SELECTOR = "#main > h1";
    public static final String BOOK_DESCRIPTION_SELECTOR = "#main > p";
    public static final List<String> CHAPTERS_DELETE_ELEMENTS = List.of("sup, a, form, br, ul, li, form");
    public static final String CHAPTER_SELECTOR = "#main";
    public static final String CHAPTER_TEXT_SELECTOR = ".book, .poem, center img, p img";
    public static final String CHAPTER_TITLE_SELECTOR = "h2, h3, h3.book";
}