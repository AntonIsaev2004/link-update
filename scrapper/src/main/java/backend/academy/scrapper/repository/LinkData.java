package backend.academy.scrapper.repository;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class LinkData {
    private List<String> tags;
    private List<String> filters;

    public LinkData(List<String> tags, List<String> filters) {
        this.tags = tags;
        this.filters = filters;
    }
}
