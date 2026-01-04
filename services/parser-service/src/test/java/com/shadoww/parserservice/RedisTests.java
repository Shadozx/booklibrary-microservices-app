package com.shadoww.parserservice;

import com.shadoww.parserservice.util.instances.ImageInstance;
import com.shadoww.parserservice.util.parser.provider.CachingRedisDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.CachingRedisImageDataProvider;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;

public class RedisTests {

    @Disabled
    @Test
    public void testRedis() throws IOException {

//        String url = "https://loveread.ec/read_book.php?id=6977&p=1";
//        CachingRedisDocumentProvider documentProvider = new CachingRedisDocumentProvider();
//
//        Document clean = documentProvider.getDocument(url);
//
//        Document cached = documentProvider.getDocument(url);
//
//        System.out.println(clean.equals(cached));
        String imageUrl = "https://loveread.ec/img/book_covers/006/6977.jpg";

        CachingRedisImageDataProvider imageDataProvider = new CachingRedisImageDataProvider();

        ImageInstance clean = imageDataProvider.parseImage(imageUrl);

        ImageInstance cached = imageDataProvider.parseImage(imageUrl);

        System.out.println(Arrays.equals(clean.getData(), cached.getData()));
    }

}
