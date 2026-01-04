package com.shadoww.parserservice.util.parser.provider;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class DefaultDocumentProvider implements DocumentProvider {

    @Override
    public Document getDocument(String url) throws IOException {
        System.out.println("Getting document by url: " + url);
        return Jsoup
                .connect(url)
                .header("Accept-Encoding", "gzip, deflate")
                .userAgent("Mozilla/5.0 (Windows NT 6.1; WOW64; rv:23.0) Gecko/20100101 Firefox/23.0")
                .maxBodySize(0)
                .timeout(60_0000)
                .get();
    }
}
