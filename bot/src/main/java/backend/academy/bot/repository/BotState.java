package backend.academy.bot.repository;

public enum BotState {
    DEFAULT,
    WAITING_FOR_TRACK_LINK,
    WAITING_FOR_TRACK_TAGS,
    WAITING_FOR_TRACK_FILTERS,
    WAITING_FOR_UNTRACK_LINK
}

