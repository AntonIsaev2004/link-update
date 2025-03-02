package backend.academy.scrapper.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@NoArgsConstructor
//@AllArgsConstructor
//public class ApiErrorResponse extends RuntimeException {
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
