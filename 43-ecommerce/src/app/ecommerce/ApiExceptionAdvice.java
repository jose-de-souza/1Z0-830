package ecommerce;

import dev.education.jpamini.PersistenceException;
import dev.education.springmini.ControllerAdvice;
import dev.education.springmini.ExceptionHandler;
import dev.education.springmini.HttpResponse;

@ControllerAdvice
public final class ApiExceptionAdvice {
    public ApiExceptionAdvice() {
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public HttpResponse invalid(IllegalArgumentException exception) {
        return HttpResponse.json(400, Json.error(exception.getMessage()));
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public HttpResponse declined(PaymentDeclinedException exception) {
        return HttpResponse.json(402, Json.error(exception.getMessage()));
    }

    @ExceptionHandler(PersistenceException.class)
    public HttpResponse conflict(PersistenceException exception) {
        return HttpResponse.json(409, Json.error("The requested change conflicts with stored data"));
    }
}