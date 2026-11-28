package dev.nelit.api.exception.photo;

import dev.nelit.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class PhotoInvalidException extends ApiException {

    public PhotoInvalidException() {
        super("PHOTO_INVALID", HttpStatus.BAD_REQUEST, "Photo must be a valid JPEG or PNG image");
    }
}
