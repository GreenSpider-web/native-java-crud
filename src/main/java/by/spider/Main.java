package by.spider;


import by.spider.server.HttpServer;

public class Main {
    public static void main(String[] args) {

        HttpServer server = new HttpServer(8080);
        System.out.println("Server host: http://localhost:8080");
        server.run();

    }
}
