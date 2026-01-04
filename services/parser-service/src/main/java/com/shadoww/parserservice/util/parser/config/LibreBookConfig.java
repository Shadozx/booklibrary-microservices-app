package com.shadoww.parserservice.util.parser.config;

import java.util.List;

public class LibreBookConfig {
    public static final String HOST = "1.librebook.me";
    public static final String AUTHOR_BOOKS_SELECTOR = "#mangaBox > div.leftContent > div > div > div > div.desc > h3 > a";
    public static final List<String> AUTHOR_BOOKS_MATCHERS = List.of("\\/list\\/person\\/.+");
    public static final String AUTHOR_NAME_SELECTOR = "h1.names > span.name";
    public static final String AUTHOR_BIOGRAPHY_SELECTOR = "div.flex-row > div.manga-description";
    public static final List<String> AUTHOR_EXCLUDED_ELEMENTS = List.of("noindex");

    public static final List<String> BOOK_MATCHERS = List.of("\\/.+");
    public static final String BOOK_IMAGE_SELECTOR = "div > img";
    public static final String BOOK_TITLE_SELECTOR = "#mangaBox > div.leftContent > h1 > span.name";
    public static final String BOOK_DESCRIPTION_SELECTOR = "#tab-description > div";
    public static final List<String> CHAPTERS_EXCLUDED_ELEMENTS = List.of(
            "body > :not(#wrap)",
            "div#wrap > :not(.container.pageBlock)",
            "div.clearfix",
            "button",
            "span.p-control",
            "span.input-group-prepend",
            "span.input-group-append",
            "p>span.note",
            "br",
            "i.fa",
            "script",
            "style",
            "a",
            "div.topControl > :not(:first-child)",
            "div.footerControl",
            "div#mangaBox > :not(.b-chapter)",
            "#new-twitt-ph",
            ".hide",
            "#twitts",
            "div.reader-controls",
            "sup"
    );

    public static final List<String> CHAPTER_ELEMENTS_TO_UNWRAP = List.of(
            ".b-chapter p:has(img)",
            ".input-group",
            "div.topControl > div",
            "div.topControl",
            "div.b-chapter",
            "div.pageBlock.container",
            "#chapterSelectorSelect",
            "#wrap > * > span"

    );
    public static final String CHAPTER_LINKS_SELECTOR = "#chapters-list > table > tbody a";

    public static final String CHAPTER_SELECTOR = "#wrap";

    public static final String CHAPTER_TITLE_SELECTOR = "span.text-cut";
    public static final String CHAPTER_TEXT_SELECTOR = "> *";
}
