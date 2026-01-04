package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.api.util.texformatters.TextFormatter;
import com.shadoww.api.util.texformatters.elements.TextElement;
import com.shadoww.api.util.texformatters.elements.TextElements;
import com.shadoww.api.util.texformatters.types.ElementType;
import com.shadoww.parserservice.util.instances.ChapterInstance;
import com.shadoww.parserservice.util.instances.ImageInstance;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DefaultImageProvider implements ImageProvider {

    private final ImageDataProvider imageDataProvider;

    public DefaultImageProvider() {
        this(new DefaultImageDataProvider());
    }

    public DefaultImageProvider(ImageDataProvider imageDataProvider) {
        this.imageDataProvider = imageDataProvider;
    }

    @Override
    public ImageInstance parseImage(String url) throws IOException {
        return imageDataProvider.parseImage(url);
    }

    @Override
    public ImageInstance addChapterImage(Element el) {
        try {
            String src = el.absUrl("src");

            System.out.println(src);
            if (src.startsWith("http")) {

                return new ImageInstance(parseImage(src));
            } else {
                Matcher matcher = Pattern.compile("base64,(?<data>.+)").matcher(src);

                ImageInstance image = new ImageInstance();
                if (matcher.find()) {
                    String data = matcher.group("data");
                    image.setData(Base64.getDecoder().decode(data));

                    return image;
                }

                throw new RuntimeException("Image wasn't found!");
            }

        } catch (IOException e) {
            System.out.println("Error about adding new image: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public TextElements getParagraphImage(Element el, ChapterInstance current, List<ImageInstance> images) {
        ImageInstance image = addChapterImage(el);

        current.addChapterImage(image);

        images.add(image);

        TextElement element = TextFormatter.parseToPattern(el.attr("src", image.getFileName()), ElementType.Image);

        return new TextElements(List.of(element));

    }
}
