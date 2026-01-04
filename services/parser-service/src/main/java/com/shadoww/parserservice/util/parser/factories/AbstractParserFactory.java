package com.shadoww.parserservice.util.parser.factories;

import com.shadoww.parserservice.util.parser.builders.ParserBuilder;
import com.shadoww.parserservice.util.parser.parsers.Parser;
import com.shadoww.parserservice.util.parser.provider.DefaultDocumentProvider;
import com.shadoww.parserservice.util.parser.provider.DocumentProvider;

public abstract class AbstractParserFactory {
    protected final String host;

    protected AbstractParserFactory(String host) {
        this.host = host;
    }

    public abstract Parser createParser();

    protected ParserBuilder createBaseParserBuilder() {
        return new ParserBuilder().host(host);
    }
}