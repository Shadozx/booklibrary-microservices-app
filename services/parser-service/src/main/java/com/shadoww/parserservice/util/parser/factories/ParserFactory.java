package com.shadoww.parserservice.util.parser.factories;


import com.shadoww.parserservice.util.parser.chapterlinks.LibreBookChapterLinks;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;
import org.jsoup.Jsoup;

import java.net.InetSocketAddress;
import java.net.Proxy;

/**
 * Factory class for creating parsers for different hosts.
 */
public final class ParserFactory {

    private ParserFactory() {
        // Private constructor to prevent instantiation
    }


    private static DocumentProvider getAncientHtmlDocument() {
        return (url -> {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("51.81.245.3", 17981));

            System.out.println(url);
            return Jsoup
                    .connect(url)
                    .proxy(proxy)
                    .timeout(120_000)
                    .get();
        });
    }

    /**
     * Creates a parser for the specified host using the provided DocumentProvider.
     *
     * @param host             The host name of the website (e.g., "1.librebook.me").
     * @param documentProvider The provider for fetching HTML documents.
     * @return A configured Parser instance.
     * @throws IllegalArgumentException if the host is not supported.
     */
    public static Parser createParserForHost(String host, DocumentProvider documentProvider) {
        System.out.println(host);
        return switch (host) {
            case "1.librebook.me" -> new LibreBookParserFactory(documentProvider).createParser();
            case "flibusta.site" -> new FlibustaSiteParserFactory(documentProvider).createParser();
            case "loveread.ec" -> new LoveReadParserFactory(documentProvider).createParser();
            case "coollib.net", "coollib.in", "coollib.xyz" ->
                    new CoolLibParserFactory(documentProvider).createParser();
            case "www.rulit.me", "rulit.me" -> new RulitParserFactory(documentProvider).createParser();
            case "militera.lib" -> new MiliteraParserFactory(documentProvider).createParser();
            case "4italka.su" -> new FourItalkaParserFactory(documentProvider).createParser();
            case "ancientrome.ru", "www.ancientrome.ru" -> new AncientRomeParserFactory(documentProvider).createParser();
            default -> throw new IllegalArgumentException("Цей сайт не підтримується: " + host);
        };
    }

    /**
     * Creates a parser for the specified host using the default DocumentProvider.
     *
     * @param host The host name of the website (e.g., "1.librebook.me").
     * @return A configured Parser instance.
     * @throws IllegalArgumentException if the host is not supported.
     */
    public static Parser createParserForHost(String host) {
        return createParserForHost(host, new DefaultDocumentProvider());
    }
}