package backend.academy.bot.exception;


import lombok.Getter;

@Getter
public class ScrapperResponseException extends RuntimeException {
    private final String userDesc;
    public ScrapperResponseException(String message) {
        super(message);
        this.userDesc = message;
    }
}
