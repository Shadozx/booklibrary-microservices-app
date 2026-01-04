package com.shadoww.parserservice.util.parser.provider;

import com.shadoww.parserservice.util.instances.ImageInstance;

import java.io.IOException;

public interface ImageDataProvider {

    ImageInstance parseImage(String url) throws IOException;
}
