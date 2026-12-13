package by.spider.server;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class HttpRequestTest {

    private HttpRequest parse(String raw) throws Exception, BadRequestException {
        return HttpRequest.parse(new ByteArrayInputStream(raw.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void parsesPostWithQueryAndForm() throws Exception, BadRequestException {
        HttpRequest r = parse("POST /register?lang=uk HTTP/1.1\r\n"
                + "Content-Length: 13\r\n"
                + "\r\n"
                + "username=anna");
        assertEquals("POST", r.method());
        assertEquals("/register", r.path());
        assertEquals("uk", r.query().get("lang"));
        assertEquals("anna", r.form().get("username"));
    }

    @Test
    void emptyStreamReturnsNull() throws Exception, BadRequestException {
        assertNull(parse(""));
    }

    @Test
    void badStartLineThrows() {
        assertThrows(BadRequestException.class, () -> parse("GARBAGE\r\n\r\n"));
    }
}