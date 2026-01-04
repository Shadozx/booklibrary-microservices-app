package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class RulitConfig {
    public static final String HOST = "www.rulit.me";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/authors\\/.+";
    public static final String AUTHOR_BOOKS_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 > div > div > article > div > div.media-body > div > div.entry-header.text-left.text-uppercase > h4 > a";
    public static final String SERIES_BOOKS_MATCHER = "\\/series\\/.+";
    public static final String SERIES_BOOKS_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 > div > div > article > div > div.media-body > div > div.entry-header.text-left.text-uppercase > h4 > a";
    public static final List<String> AUTHOR_MATCHERS = List.of("\\/authors\\/.+");
    public static final String AUTHOR_NAME_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 > div > div > h2";
    public static final String BOOK_IMAGE_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 div.post-thumb.col-sm-6.text-center > img";
    public static final List<String> BOOK_MATCHERS = List.of("\\/books\\/.+", "\\/series\\/.+", "\\/authors\\/.+");
    public static final String BOOK_TITLE_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 > div > div > h2";
    public static final String BOOK_DESCRIPTION_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div.col-lg-9 > div > div > article:nth-child(2) > div:nth-child(2) > div > div > p";
    public static final String CHAPTERS_LINKS_READ_URL_SUFFIX = "read";
    public static final String CHAPTERS_LINKS_SELECTOR = "ul.pagination > li.active a";
    public static final List<String> CHAPTERS_DELETE_ELEMENTS = List.of(".hidden-xs, div.empty-line, span.title, a, sup, .note_section, .page_divided_line");
    public static final String CHAPTER_SELECTOR = "body > div.boxed.container > div > div:nth-child(2) > div > div.row.page-content-row > div > article>*";
    public static final String CHAPTER_TITLE_SELECTOR = "div.title";
}