package by.spider.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public record HttpRequest (
        String method,
        String path,
        Map<String, String> query,
        Map<String, String> headers,
        Map<String, String> form
) {
    private static final int MAX_HEADER_BYTES = 8192;

    public HttpRequest {
        query   = Map.copyOf(query);
        headers = Map.copyOf(headers);
        form    = Map.copyOf(form);
    }

    static String readLine(InputStream in) throws IOException, BadRequestException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int b;
        while((b = in.read()) != -1) {
            if(b == '\n') break;
            if(b != '\r') buf.write(b);
            if(buf.size()>MAX_HEADER_BYTES) {
                throw new BadRequestException("Header line too long");
            }
        }
        if(b == -1 && buf.size() == 0) return null;
        return buf.toString(StandardCharsets.US_ASCII);
    }

    static Map<String, String> parseParams(String st) throws BadRequestException {
        Map<String, String> result = new HashMap<>();
        String[] pairs = st.split("&");
        for (int i = 0; i<pairs.length; i++ ) {
            String pair = pairs[i];
            if(pair.isEmpty())
                continue;
            String[] kv = pair.split("=", 2);
            String key = kv[0];
            String value = (kv.length>1) ? kv[1] : "";
            try {
                result.put(URLDecoder.decode(key, StandardCharsets.UTF_8), URLDecoder.decode(value, StandardCharsets.UTF_8));
            }
            catch (IllegalArgumentException e) {
                throw new BadRequestException("Bad encoding: "+pair);
            }
        }
        return result;
    }

    public static HttpRequest parse(InputStream in) throws IOException, BadRequestException {
        int headerBytes = 0;
        String startLine = readLine(in);
        if(startLine == null || startLine.isEmpty())
            return null;
        headerBytes+= startLine.length()+2;
        String[] arraySL = startLine.split(" ");
        if(arraySL.length!=3)
            throw new BadRequestException("Malformed request line: " + startLine);

        String method = arraySL[0];

        String pathAndQuery = arraySL[1];
        int index = pathAndQuery.indexOf('?');
        String path;
        String fullQuery;
        Map<String, String> query = new HashMap<>();
        if(index==-1) {
            path = pathAndQuery;
            fullQuery = "";
        }
        else {
            path = pathAndQuery.substring(0, index);
            fullQuery = pathAndQuery.substring(index+1);
            query = parseParams(fullQuery);
        }

        Map<String, String> headers = new HashMap<>();
        String line;
        while((line = readLine(in)) != null && !line.isEmpty()) {
            headerBytes+=line.length()+2;
            if(headerBytes>MAX_HEADER_BYTES) {
                throw new BadRequestException("Headers too large");
            }
            int colon = line.indexOf(':');
            if(colon>0) {
                String key = line.substring(0, colon).trim().toLowerCase();
                String value = line.substring(colon+1).trim();
                headers.put(key, value);
            }
            if(colon<=0) {
                throw new BadRequestException("Malformed header: " + line);
            }
        }
        if (line == null) {
            throw new BadRequestException("Unexpected end of headers");
        }

        int lengthForm = 0;
        String cl = headers.get("content-length");
        if(cl!=null) {
            try {
                lengthForm = Integer.parseInt(cl);
            } catch (NumberFormatException e) {
                throw new BadRequestException("Invalid Content-Length: " + cl);
            }
            if (lengthForm < 0 || lengthForm > 1_048_576) {
                throw new BadRequestException("Bad Content-Length: " + lengthForm);
            }
        }
        Map<String, String> form = new HashMap<>();
        byte[] bytesForm = in.readNBytes(lengthForm);
        if(bytesForm.length!=lengthForm) {
            throw new BadRequestException("Body shorter than Content-Length");
        }
        String fullForm = new String(bytesForm, StandardCharsets.UTF_8);
        form = parseParams(fullForm);



        return new HttpRequest(method, path, query, headers, form);
    }
}
