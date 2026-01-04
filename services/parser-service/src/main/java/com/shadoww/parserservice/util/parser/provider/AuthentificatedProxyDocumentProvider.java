package com.shadoww.parserservice.util.parser.provider;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;

public class AuthentificatedProxyDocumentProvider implements DocumentProvider {

    private final Proxy proxy;

    private String username;

    private String password;

    public AuthentificatedProxyDocumentProvider() {
        this("23.95.150.145", 6114, "wsoufnya", "1qb98418hxo2");
    }

    public AuthentificatedProxyDocumentProvider(String hostName, int port, String username, String password) {
        this(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(hostName, port)));
        this.username = username;
        this.password = password;
    }

    public AuthentificatedProxyDocumentProvider(Proxy proxy) {
        this.proxy = proxy;
    }


    @Override
    public Document getDocument(String url) throws IOException {


        System.out.println("Getting document by: proxy and url: " + url);

//        Authenticator.setDefault(new Authenticator() {
//            @Override
//            public PasswordAuthentication getPasswordAuthentication() {
//                System.out.println(getRequestorType());
//                if (getRequestorType() == RequestorType.PROXY) {
//                    return new PasswordAuthentication(
//                            "wsoufnya",
//                            "1qb98418hxo2".toCharArray()
//                    );
//                }
//
//                return null;
//            }
//        });
        System.setProperty("jdk.http.auth.tunneling.disabledSchemes", "");
//        System.setProperty("jsoup.useHttpClient", "false");

        return Jsoup
                .connect(url)
                .header("Accept-Encoding", "gzip, deflate")
                .userAgent("Mozilla/5.0 (Windows NT 6.1; WOW64; rv:23.0) Gecko/20100101 Firefox/23.0")
                .proxy(proxy)
                .auth(auth -> {
                    System.out.println("Is proxy:" + auth.isProxy());
                    if (auth.isProxy()) {
                        System.out.println("proxy is here)");
                        return auth.credentials(
                                username,
                                password
                        );
                    }
                    return null;
                })
                .maxBodySize(0)
                .timeout(60_0000)
                .get();
    }
}
