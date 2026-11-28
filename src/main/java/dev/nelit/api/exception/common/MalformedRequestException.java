package dev.nelit.api.exception.common;

import dev.nelit.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class MalformedRequestException extends ApiException {

    public MalformedRequestException() {
        super("MALFORMED_REQUEST", HttpStatus.BAD_REQUEST, "Request body is missing or malformed");
    }
}
