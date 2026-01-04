package com.shadoww.parserservice.util.parser.provider;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;

public class ProxyDocumentProvider implements DocumentProvider {

    private final Proxy proxy;

    public ProxyDocumentProvider() {
        this("23.95.150.145", 6114);
    }
//    public ProxyDocumentProvider() {
//        this("23.157.88.25", 1080, "wsoufnya", "1qb98418hxo2");
//    }


    public ProxyDocumentProvider(String hostName, int port) {
        this(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(hostName, port)));
    }


    public ProxyDocumentProvider(Proxy proxy) {
        this.proxy = proxy;
    }

    @Override
    public Document getDocument(String url) throws IOException {


        System.out.println("Getting document by: proxy and url: " + url);

        return Jsoup
                .connect(url)
                .header("Accept-Encoding", "gzip, deflate")
                .userAgent("Mozilla/5.0 (Windows NT 6.1; WOW64; rv:23.0) Gecko/20100101 Firefox/23.0")
                .proxy(proxy)
                .maxBodySize(0)
                .timeout(60_0000)
                .get();
    }

    private void disableSASL() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                            return null;
                        }

                        public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                        }

                        public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
                        }
                    }
            };

            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
