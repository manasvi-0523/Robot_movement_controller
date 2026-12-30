package robotics.web;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import robotics.controller.MovementController;
import robotics.exception.InvalidRobotOperationException;

public class BrowserDemo {
    private static String json(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                       .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t") + "\"";
    }
    private static void respond(HttpExchange ex, int status, String mime, byte[] data) throws IOException {
        ex.getResponseHeaders().set("Content-Type", mime);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, data.length);
        try (OutputStream out = ex.getResponseBody()) { out.write(data); }
    }
    private static void evaluate(HttpExchange ex) throws IOException {
        String output;
        long start = System.nanoTime();
        if (!"POST".equals(ex.getRequestMethod())) {
            respond(ex, 405, "application/json", "{\"error\":\"POST required\"}".getBytes(StandardCharsets.UTF_8));
            return;
        }
        try {
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            InputStream in = ex.getRequestBody();
            byte[] buf = new byte[512];
            for (int n; (n = in.read(buf)) != -1;) {
                if (b.size() + n > 4096) throw new IllegalArgumentException("Input is too large.");
                b.write(buf, 0, n);
            }
            Map<String,String> values = new HashMap<>();
            for (String pair : new String(b.toByteArray(), StandardCharsets.UTF_8).split("&")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) values.put(URLDecoder.decode(parts[0], "UTF-8"), URLDecoder.decode(parts[1], "UTF-8"));
            }
            String name = values.get("name");
            if (name == null || name.trim().isEmpty())
                throw new InvalidRobotOperationException("Robot name is required.");
            output = MovementController.evaluate(Integer.parseInt(values.get("id")), name,
                values.get("type"), Double.parseDouble(values.get("dist")),
                Double.parseDouble(values.get("battery")));
        } catch (InvalidRobotOperationException e) {
            output = "InvalidRobotOperationException: " + e.getMessage();
        } catch (RuntimeException e) {
            output = "InvalidRobotOperationException: Enter valid robot ID, name, type, distance and battery energy.";
        }
        long ms = Math.round((System.nanoTime() - start) / 1000000.0);
        String data = "{\"output\":" + json(output) + ",\"ms\":" + ms
            + ",\"runtime\":" + json("Java " + System.getProperty("java.version")) + "}";
        respond(ex, 200, "application/json; charset=utf-8", data.getBytes(StandardCharsets.UTF_8));
    }
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8765;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/evaluate", BrowserDemo::evaluate);
        server.createContext("/fonts/", ex -> {
            String path = ex.getRequestURI().getPath();
            if (!path.equals("/fonts/IBMPlexSans_400Regular.ttf")
                    && !path.equals("/fonts/IBMPlexSans_700Bold.ttf")) {
                respond(ex,404,"text/plain","Not found".getBytes(StandardCharsets.UTF_8));return;
            }
            try (InputStream in = BrowserDemo.class.getResourceAsStream(path)) {
                if(in==null){respond(ex,404,"text/plain","Font not found".getBytes(StandardCharsets.UTF_8));return;}
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buf=new byte[8192];
                for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);
                respond(ex,200,"font/ttf",out.toByteArray());
            }
        });
        server.createContext("/", ex -> {
            if (!"/".equals(ex.getRequestURI().getPath())) {
                respond(ex,404,"text/plain","Not found".getBytes(StandardCharsets.UTF_8)); return;
            }
            try (InputStream in = BrowserDemo.class.getResourceAsStream("/index.html")) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[2048];
                for (int n; (n = in.read(buf)) != -1;) out.write(buf,0,n);
                respond(ex,200,"text/html; charset=utf-8",out.toByteArray());
            }
        });
        server.start();
        String url = "http://127.0.0.1:" + port + "/";
        System.out.println("Robotics Movement Controller: " + url);
        System.out.println("Keep this window open. Press Ctrl+C to stop.");
        if (args.length < 2 || !"--no-open".equals(args[1])) {
            try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(url)); }
            catch (Exception e) { System.out.println("Open the URL in your browser."); }
        }
    }
}
