package by.spider.controller;

import by.spider.repository.UserDao;
import by.spider.server.HttpResponse;
import by.spider.model.User;
import by.spider.view.HtmlView;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class Controller
{
    public void handlePOST(String body, OutputStream outputStream) {
        User.UserBuilder builder = User.builder();

        for (String pair : body.split("&")) {
            if (pair.isBlank()) {
                continue;
            }
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length < 2) {
                continue;
            }
            String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);

            switch (key) {
                case "username" -> builder.username(value);
                case "email" -> builder.email(value);
                case "password" -> builder.password(value);
            }
        }
        HttpResponse writeResponse = new HttpResponse();
        try {
            User user = builder.build();
            UserDao.handleUserPOST(user);
            writeResponse.sendHtmlResponse(outputStream, 200, HtmlView.successfullyRequest());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                writeResponse.sendHtmlResponse(outputStream, 500, "<html><body><h1>Помилка сервера</h1><p>Не вдалося зберегти користувача.</p></body></html>");
            } catch (IOException ioException) {
                throw new RuntimeException(ioException);
            }
        }
    }
    public void handleGet(OutputStream outputStream, String path) {
        HttpResponse writeResponse = new HttpResponse();
        try {
            if (path.equalsIgnoreCase("/") || path.equalsIgnoreCase("/register")) {
                writeResponse.sendHtmlResponse(outputStream, 200, HtmlView.renderRegistrationForm());
                return;
            }
            writeResponse.sendHtmlResponse(outputStream, 404, HtmlView.notFound());
        } catch (Exception e) {
            e.printStackTrace();
            try {
                writeResponse.sendHtmlResponse(outputStream, 500, "<html><body><h1>Помилка сервера</h1><p>Не вдалося отримати дані.</p></body></html>");
            } catch (IOException ioException) {
                throw new RuntimeException(ioException);
            }
        }
    }
}
