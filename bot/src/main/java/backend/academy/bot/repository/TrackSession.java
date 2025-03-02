package backend.academy.bot.repository;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class TrackSession {
    private String link;
    private List<String> tags = new ArrayList<>();
    private List<String> filters = new ArrayList<>();
}
