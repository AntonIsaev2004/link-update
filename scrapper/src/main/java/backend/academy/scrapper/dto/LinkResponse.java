package backend.academy.scrapper.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class LinkResponse {
//    private long id;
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
