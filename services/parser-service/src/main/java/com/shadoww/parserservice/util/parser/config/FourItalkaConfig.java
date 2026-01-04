package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class FourItalkaConfig {
    public static final String HOST = "4italka.su";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/author\\/.+\\.htm";
    public static final String AUTHOR_BOOKS_SELECTOR = "#page > main > div.author-books > div > div > div.short-recent-items.extended.boxes-6.figure-m-v-10 > div > div.desc-content > h4 > a";
    public static final List<String> BOOK_MATCHERS = List.of("\\/\\w+\\/\\w+\\/\\d+\\/fulltext\\.htm", "\\/\\w+\\/\\w+\\/\\d+\\.htm");
    public static final String BOOK_TITLE_SELECTOR = "#page > main > div.about-book > div.about-book__desc > div.about-book__desc-info > h1";
    public static final String BOOK_DESCRIPTION_SELECTOR = "#page > main > div.about-book > div.about-book__desc > div.about-book__desc-info > div.about-book__desc-info-txt > p";
    public static final String CHAPTER_TITLE_SELECTOR = "h3";
    public static final String CHAPTER_SELECTOR = "#book > div > div > div.toread-text.m-v-30 > div.text-content.box-md-8.m-auto > *";
}