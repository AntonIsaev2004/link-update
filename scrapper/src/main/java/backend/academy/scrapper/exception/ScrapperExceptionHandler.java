package backend.academy.scrapper.exception;

import backend.academy.dto.ApiErrorResponse;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class ScrapperExceptionHandler {

    @ExceptionHandler(ChatAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(ChatAlreadyExistsException ex) {
        log.error("Ошибка при добавлении чата: чат уже существует");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Чат уже существует", "400", ex.getClass().getSimpleName(), ex.getMessage(), List.of()));
    }

    @ExceptionHandler(ChatNotExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(ChatNotExistsException ex) {
        log.error("Ошибка при удалении чата: чата не существует");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Чата не существует", "400", ex.getClass().getSimpleName(), ex.getMessage(), List.of()));
    }

    @ExceptionHandler(AlreadyTrackedLinkException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(AlreadyTrackedLinkException ex) {
        log.error("Ошибка при добавлении ссылки: ссылка уже отслеживается");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Ссылка уже отслеживается", "400", ex.getClass().getSimpleName(), ex.getMessage(), List.of()));
    }

    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(InvalidUrlException ex) {
        log.error("Ошибка при добавлении ссылки: неподдерживаемый формат ссылки");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Неподдерживаемый формат ссылки",
                        "400",
                        ex.getClass().getSimpleName(),
                        ex.getMessage(),
                        List.of()));
    }

    @ExceptionHandler(LinkNotExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(LinkNotExistsException ex) {
        log.error("Ошибка при удалении ссылки: ссылка не отслеживается");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Вы не отслеживаете данную ссылку",
                        "400",
                        ex.getClass().getSimpleName(),
                        ex.getMessage(),
                        List.of()));
    }

    @ExceptionHandler(RepoNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleScrapperException(RepoNotFoundException ex) {
        log.error("Ошибка при добавлении ссылки: не существует репозитория github");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Такого репозитория не существует",
                        "400",
                        ex.getClass().getSimpleName(),
                        ex.getMessage(),
                        List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex) {
        log.error("Внутренняя ошибка сервера: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorResponse(
                        "Внутренняя ошибка сервера", "500", ex.getClass().getSimpleName(), ex.getMessage(), List.of()));
    }
}
