package backend.academy.scrapper.exception;

import backend.academy.scrapper.dto.ApiErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class ScrapperExceptionHandler {

    @ExceptionHandler(ChatAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(ChatAlreadyExistsException ex) {
        log.error("Ошибка при добавлении чата: чат уже существует");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ApiErrorResponse(
                "чат уже существует",
                "400",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                List.of()
            ));
    }

    @ExceptionHandler(ChatNotExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(ChatNotExistsException ex) {
        log.error("Ошибка при удалении чата: чата не существует");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ApiErrorResponse(
                "чата не существует",
                "400",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                List.of()
            ));
    }

    @ExceptionHandler(TMPException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(TMPException ex) {
        log.error("TMPException");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ApiErrorResponse(
                "TMPException",
                "400",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                List.of()
            ));
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex) {
        log.error("Внутренняя ошибка сервера: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ApiErrorResponse(
                "Внутренняя ошибка сервера",
                "500",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                List.of()
            ));
    }
}
