package com.shadoww.parserservice.util.parser.parsers;


import com.shadoww.parserservice.util.formatters.ChapterFormatter;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.chapterlinks.ChapterLinks;
import com.shadoww.parserservice.util.parser.processor.ChapterPageProcessor;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelector;
import com.shadoww.parserservice.util.parser.selectors.ChapterSelectors;
import com.shadoww.parserservice.util.parser.statistics.ChapterParserStatistics;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.*;

public class ChapterParser {

    @Setter
    private DocumentProvider documentProvider = new DefaultDocumentProvider();
    @Setter
    private ChapterSelectors chapterSelectors;

    @Getter
    private List<ChapterInstance> chapters;

    @Getter
    private final List<ImageInstance> chapterImages = new ArrayList<>();

    private final ChapterPageProcessor processor;

    private String bookUrl;

    @Getter
    private ChapterParserStatistics statistics;

    public ChapterParser(ChapterPageProcessor processor) {
        this.processor = processor;
        processor.setChapterImages(chapterImages);
    }


    public List<ChapterInstance> parse(String bookUrl) throws IOException {
        validateInputData(bookUrl);

        validateChapterSelectors();

        initialize();

        List<String> links = getLinks(chapterSelectors);

        if (links == null || links.isEmpty()) {
            return new ArrayList<>();
        }

        List<ChapterInstance> chapterInstances = new ArrayList<>();

        for (String link : links) {
            chapterInstances.addAll(processPage(link));
        }

        return chapters = ChapterFormatter.addChapterNumber(ChapterFormatter.formatChapters(chapterInstances));
    }


    public List<ChapterInstance> parseParallel(String bookUrl, ExecutorService executorService) throws IOException {
        validateInputData(bookUrl);

        validateChapterSelectors();

        initialize();

        List<String> links = getLinks(chapterSelectors);

//        links = links.stream().limit(5).toList();

        if (links == null || links.isEmpty()) {
            return List.of();
        }

        List<ChapterInstance> chapterInstances = processTasks(executorService, links);
        return chapters = ChapterFormatter.addChapterNumber(ChapterFormatter.formatChapters(chapterInstances));
    }

    public List<ChapterInstance> parseParallel(String bookUrl) throws IOException {
        return parseParallel(bookUrl, Executors.newFixedThreadPool(4));
    }

    public List<ChapterInstance> parse(Document htmlDocument) {

        validateChapterSelectors();

        initialize();

        List<ChapterInstance> chapterInstances = processor.process(htmlDocument);

        return chapters = ChapterFormatter.addChapterNumber(ChapterFormatter.formatChapters(chapterInstances));
    }

    private void validateInputData(String bookUrl) {
        this.bookUrl = Objects.requireNonNull(bookUrl, "Book URL must not be null");

    }

    private void validateChapterSelectors() {
        Objects.requireNonNull(chapterSelectors, "Chapter selectors must not be null");

        if (Objects.isNull(chapterSelectors.getSelectors()) || chapterSelectors.getSelectors().isEmpty()) {
            throw new IllegalArgumentException("Chapters selectors are null");
        }

        if(Objects.isNull(chapterSelectors.getChapterLinks())) {
            throw new IllegalArgumentException("Chapter links are null!");
        }
    }

    private void initialize() {
        statistics = new ChapterParserStatistics();

        processor.setStatistics(statistics);
    }



    private List<ChapterInstance> processPage(String link) throws IOException {

        return processor.process(link);
    }

    private List<ChapterInstance> processTasks(ExecutorService executorService, List<String> links) throws IOException {
        System.err.println("Processing " + links.size() + " links in parallel");
        List<Callable<List<ChapterInstance>>> tasks = links.stream()
                .map(u -> (Callable<List<ChapterInstance>>) () -> processPage(u))
                .toList();
        List<ChapterInstance> allChapterInstances = new ArrayList<>();
        try {
            List<Future<List<ChapterInstance>>> futures = executorService.invokeAll(tasks);
            for (var future : futures) {
                try {
                    var chapterInstances = future.get();
                    if (chapterInstances != null && !chapterInstances.isEmpty()) { // Виправлена умова
                        allChapterInstances.addAll(chapterInstances);
                    }
                } catch (ExecutionException e) {
                    System.err.println("Error processing chapter: " + e.getMessage());
                    System.err.println("Stopped processing chapter instances");
                    futures.forEach(f -> f.cancel(true));
                }
            }
        } catch (InterruptedException e) {
            System.err.println("Parallel processing interrupted: " + e.getMessage());
            System.err.println("All processed interrupted. Stop processing parsing chapter instances!");
            Thread.currentThread().interrupt();
            throw new IOException("Parallel processing was interrupted", e);
        } finally {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                    System.err.println("Executor did not terminate in time, forcing shutdown");
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
                System.err.println("Shutdown interrupted: " + e.getMessage());
            }
        }
        return allChapterInstances;
    }


    /**
     * книжка:
     * селектор глави
     * селектор опису
     * <p>
     * фотографія книжки:
     * селектор на фотографію
     * <p>
     * глави:
     * глава:
     * селектор на назву глави
     * селектор на текст
     * <p>
     * <p>
     * пишемо функцію яка дає силки на глави
     * <p>
     */

    //
    private List<String> getLinks(ChapterSelectors chapterSelectors) throws IOException {

        Document document = documentProvider.getDocument(bookUrl);

        for (ChapterSelector chapterSelector : chapterSelectors.getSelectors()) {

            ChapterLinks chapterLinks = Optional.ofNullable(chapterSelector.getChapterLinks()).orElse(chapterSelectors.getChapterLinks());

            List<String> links = chapterLinks.getChapterLinks(bookUrl, document.clone());

            if (Objects.nonNull(links) && !links.isEmpty())  {
                return links;
            }
        }

        return List.of();
    }

}

/*
 *
 * Парсер:
 * селектор на кількість глав якщо такий є
 * <p>
 * список глав селекторів який буде йти по списку якщо один не дав хорошого результату
 * Глав селектор:
 * <p>
 */