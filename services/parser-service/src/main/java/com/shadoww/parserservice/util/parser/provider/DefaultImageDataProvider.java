package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.Connection;
import org.jsoup.Jsoup;

import java.io.IOException;
import java.util.UUID;

public class DefaultImageDataProvider implements ImageDataProvider {
    @Override
    public ImageInstance parseImage(String url) throws IOException {
        System.out.println("Parsing image by url: " + url);
        ImageInstance image = new ImageInstance();

        // temp filename to indentify in future this image and his data
        image.setFileName(UUID.randomUUID() + ".jpeg");

        Connection.Response response = Jsoup.connect(url)
                .ignoreContentType(true)
                .execute();

        image.setContentType("image/jpeg");

//        image.setData(new byte[5]);
        image.setData(response.bodyAsBytes());

        return image;
    }
}
