package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class AncientRomeConfig {
    public static final String HOST = "ancientrome.ru";
    public static final String AUTHOR_BOOKS_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > div > a";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/publ\\/.+\\/index\\.htm";
    public static final String AUTHOR_NAME_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > h1";
    public static final String AUTHOR_BIOGRAPHY_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > div:nth-child(3)";
    public static final String BOOK_IMAGE_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > img:nth-child(1)";
    public static final List<String> BOOK_MATCHERS = List.of("\\/antlitr\\/.+\\/index.+\\.htm");
    public static final String BOOK_TITLE_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > h1";
    public static final String BOOK_DESCRIPTION_SELECTOR = "body > table > tbody > tr > td:nth-child(2) > table:nth-child(3) > tbody > tr > td > div:nth-child(3)";
    public static final String CHAPTERS_LINKS_SELECTOR = "div a";
    public static final List<String> CHAPTER_EXCLUDED_ELEMENTS = List.of(
            "div.gl",
            "div.hr",
            "div.ogl",
            "div.ignored",
            "div.aut",
            "div.head table",
            "a[href]",
            "sup",
            "br",
            "li",
            "script",
            "small",
            "img"
    );
    public static final String CHAPTER_SELECTOR = "div.center > *";
    public static final String CHAPTER_TITLE_SELECTOR = "h1";

    public static final List<String> CHAPTER_ELEMENTS_TO_UNWRAP = List.of(
            "a",
            "span",
            "font",
            "div.head",
            "div.otext",
            "div.text1"
    );
}