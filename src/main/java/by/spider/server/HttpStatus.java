package by.spider.server;

public enum HttpStatus {
    OK(200, "OK"),
    SEE_OTHER(303, "See Other"),
    BAD_REQUEST(400, "Bad Request"),
    NOT_FOUND(404, "Not Found"),
    METHOD_NOT_ALLOWED(405, "Method Not Allowed"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");





    private final int code;
    private final String reason;

    HttpStatus(int code, String reason) {
        this.code = code;
        this.reason = reason;
    }
    public int getCode() {
        return code;
    }
    public String getReason() {
        return reason;
    }
    public String getFullStatus() {
        return "HTTP/1.1 " + code + " " + reason;
    }
}
