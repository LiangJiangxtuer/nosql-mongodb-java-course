package com.jiangliang.nosql.mongodb.web;

import com.mongodb.client.MongoDatabase;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * 基于 JDK HttpServer 的轻量 Web 服务器。
 */
public class TeachingWebServer {
    private final HttpServer server;

    public TeachingWebServer(MongoDatabase database, int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/api", new TeachingApiHandler(database));
        this.server.createContext("/", new StaticResourceHandler());
        this.server.setExecutor(Executors.newFixedThreadPool(8));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(1);
    }
}
