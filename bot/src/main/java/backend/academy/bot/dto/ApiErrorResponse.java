package backend.academy.bot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class ApiErrorResponse {
//    private String description;
//    private String code;
//    private String exceptionName;
//    private String exceptionMessage;
//    private List<String> stacktrace;
//}

public record ApiErrorResponse(
    String description,
    String code,
    String exceptionName,
    String exceptionMessage,
    List<String> stacktrace
){}
