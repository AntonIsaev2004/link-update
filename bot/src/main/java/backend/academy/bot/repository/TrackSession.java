package backend.academy.bot.repository;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrackSession {
    private String link;
    private List<String> tags = new ArrayList<>();
    private List<String> filters = new ArrayList<>();
}
