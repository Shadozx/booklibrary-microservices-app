package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class LoveReadConfig {
    public static final String HOST = "loveread.ec";
    public static final String BOOK_IMAGE_SELECTOR = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td:nth-child(2) > table > tbody > tr > td > table > tbody > tr:nth-child(2) > td > p > a:nth-child(1) > img";
    public static final String AUTHOR_BOOKS_SELECTOR = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td.letter_nav_bg > table > tbody > tr:nth-child(2) > td > div > div > ul > li > ul > li > a";
    public static final String AUTHOR_BOOKS_MATCHER = "\\/biography-author\\.php\\?author=.+";
    public static final String AUTHOR_BOOKS_DELETE_ELEMENTS = "span";
    public static final String SERIES_BOOKS_MATCHER = "\\/series-books\\.php\\?id=\\d+";
    public static final String SERIES_BOOKS_SELECTOR = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td.letter_nav_bg > table:nth-child(1) > tbody > tr > td:nth-child(3) > p:nth-child(1) > a";
    public static final String AUTHOR_NAME_SELECTOR = "h2";
    public static final String AUTHOR_BIOGRAPHY_SELECTOR = "div.bodyUnit";
    public static final List<String> AUTHOR_EXCLUDED_ELEMENTS = List.of("img, div[style], div.authorBooks");
    public static final List<String> AUTHOR_MATCHERS = List.of("\\/biography-author\\.php\\?author=.+");
    public static final String SERIES_NAME_SELECTOR = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td.letter_nav_bg > table:nth-child(1) > tbody > tr:nth-child(1) > td > div";
    public static final String SERIES_AUTHOR_NAME_SELECTOR = "h2";
    public static final String SERIES_MATCHER = "\\/series-books\\.php\\?id=\\d+";
    public static final List<String> BOOK_MATCHERS = List.of(".+\\/book\\-comments\\.php\\?book=\\d+", ".+\\/view_global\\.php\\?id=\\d+");
    //    public static final String BOOK_TITLE_SELECTOR = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td:nth-child(2) > table > tbody > tr > td > div > table > tbody > tr:nth-child(2) > td > p > strong";
    public static final String BOOK_TITLE_SELECTOR = "div.blAboutBook p:first-of-type";
    public static final String BOOK_DESCRIPTION_SELECTOR = ".blTextBook";
    public static final List<String> BOOK_EXCLUDED_ELEMENTS_SELECTORS = List.of("span", "script", "a", "li", "ol", "h1", "div.blFooter", "div.blHeader", "div.blTextBook > div[class]", "div.blTextBook > div > p:last-of-type");
    public static final List<String> BOOK_ELEMENTS_TO_UNWRAP = List.of("div.blTextBook > div");
    public static final String BOOK_SCOPE_SELECTOR = ".blCenter";
    public static final String CHAPTERS_LINKS_SELECTOR = "div.navigation a";
    public static final List<String> CHAPTERS_EXCLUDED_ELEMENTS = List.of("img.book-cover", "br", "sup", "a", "form", "div.navigation", "p[align]", "div:not([class])[style^=text-align]", "div#AdsKeeperTop", "div.textBook > :not(table)", "ul");

    public static final List<String> CHAPTERS_ELEMENTS_TO_UNWRAP = List.of(
            "td",
            "tr",
            "tbody",
            "table"
//            ,
//            "div.textBook div:not(.take_h1)"
    );
//    public static final String CHAPTER_SELECTOR_1 = "body > table > tbody > tr:nth-child(2) > td > table > tbody > tr > td.tb_read_book > div";
    public static final String CHAPTER_SELECTOR_1 = "div.textBook";
    public static final String CHAPTER_SELECTOR_2 = "div.MsoNormal";
    public static final String CHAPTER_TITLE_SELECTOR = "div.take_h1";
    public static final String CHAPTER_TEXT_SELECTOR = "> *";
}