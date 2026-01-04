package com.shadoww.parserservice.util.parser.parsers;


import com.shadoww.parserservice.util.instances.*;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Setter
@Getter
public class Parser {

    // парсери
    private BooksParser booksParser;
    private BookImageParser bookImageParser;

    private BookParser bookParser;

    private ChapterParser chapterParser;

    private AuthorParser authorParser;

    private BookSeriesParser bookSeriesParser;

    private String host;

    private List<ChapterInstance> chapters;

    private List<ImageInstance> images;

    public boolean canParseBook(String url) {
        checkIsUrlNull(url);

        if (bookParser == null) return false;

        return bookParser.canParseBook(url);
    }

    public boolean canParseAuthorBooks(String url) {

        checkIsUrlNull(url);

        if (booksParser == null) return false;

        return booksParser.canParseAuthor(url);
    }

    public boolean canParseBookSeriesBooks(String url) {

        checkIsUrlNull(url);

        if (booksParser == null) return false;

        return booksParser.canParseBookSeries(url);
    }

    public boolean canParseBookImage() {

        return bookImageParser != null;
    }

    public boolean canParseAuthor(String url) {

        checkIsUrlNull(url);

        if (authorParser == null) {
            return false;
        }

        return authorParser.canParseAuthor(url);
    }

    public boolean canParseBookSeries(String url) {

        checkIsUrlNull(url);

        if (bookSeriesParser == null) {
            return false;
        }

        return bookSeriesParser.canParseBookSeries(url);
    }

    public boolean canParseChapters() {
        return chapterParser != null;
    }
    public BookInstance parseBook(String url) throws IOException {

        checkIsUrlNull(url);

        if(!canParseBook(url)) {
            throw new IllegalArgumentException("Немає здатності парсити книг!");
        }

        return bookParser.parse(url);
    }

    public ImageInstance parseBookImage(String url) throws IOException {

        checkIsUrlNull(url);

        if (!canParseBookImage()) {
            throw new IllegalArgumentException("Немає здатності парсити фото книги");
        }

        return bookImageParser.parse(url);

    }

    public List<ChapterInstance> parseChapters(String url, BookInstance book) throws IOException {

        checkIsUrlNull(url);

        if (!canParseChapters()) {
            throw new IllegalArgumentException("Немає здатності парсити розділи книги");
        }

        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути пустою!");
        }

        chapters = chapterParser.parse(url);

        images = chapterParser.getChapterImages();

        return chapters;
    }

    public List<ChapterInstance> parseParallelChapters(String url, BookInstance book) throws IOException {

        checkIsUrlNull(url);

        if (!canParseChapters()) {
            throw new IllegalArgumentException("Немає здатності парсити розділи книги");
        }

        if (book == null) {
            throw new IllegalArgumentException("Книга не може бути пустою!");
        }

        chapters = chapterParser.parseParallel(url);

        images = chapterParser.getChapterImages();

        return chapters;
    }

    public AuthorInstance parseAuthor(String url) throws IOException {

        checkIsUrlNull(url);

        if (!canParseAuthor(url)) {
            throw new IllegalArgumentException("Немає здатності парсити автора");
        }

        return authorParser.parse(url);
    }
    public BookSeriesInstance parseBookSeries(String url) throws IOException {

        checkIsUrlNull(url);

        if (!canParseBookSeries(url)) {
            throw new IllegalArgumentException("Немає здатності парсити серії книг");
        }

        return bookSeriesParser.parseSeries(url);
    }

    public List<String> parseBooksByAuthor(String authorUrl) throws IOException {
        checkIsUrlNull(authorUrl);

        if (!canParseAuthorBooks(authorUrl)) {
            throw new IllegalArgumentException("Немає здатності парсити книги автора!");
        }

        return booksParser.parseByAuthor(authorUrl);
    }

    public List<String> parseBooksBySeries(String seriesUrl) throws IOException {

        checkIsUrlNull(seriesUrl);

        if (!canParseBookSeriesBooks(seriesUrl)) {
            throw new IllegalArgumentException("Немає здатності парсити серії книг!");
        }


        return booksParser.parseBySeries(seriesUrl);
    }

    public List<ChapterInstance> parse(Document document) {
        if (Objects.isNull(document)) {
            throw new IllegalArgumentException("Document cannot be empty!");
        }

        return chapterParser.parse(document);
    }

    private void checkIsUrlNull(String url) {
        if (url == null) {
            throw new IllegalArgumentException("Силка не може бути пустою!");
        }
    }
}
