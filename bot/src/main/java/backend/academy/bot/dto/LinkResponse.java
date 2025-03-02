package backend.academy.bot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.List;


//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class LinkResponse {
//    private Long id;
//    private String url;
//    private List<String> tags;
//    private List<String> filters;
//
//    @Override
//    public String toString() {
//        return "Ссылка " + this.url + "\nТеги: " + this.tags.toString() + "\nФильтры: " + this.filters.toString();
//    }
//}

public record LinkResponse (
     Long id,
     String url,
     List<String> tags,
     List<String> filters
) {}
