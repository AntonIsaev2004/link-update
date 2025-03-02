package backend.academy.bot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class AddLinkRequest {
//    private String link;
//    private List<String> tags;
//    private List<String> filters;
//}
public record AddLinkRequest (
    String link,
    List<String> tags,
    List<String> filters
) {}
