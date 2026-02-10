public class Movie {
    private final String id;
    private final String title;

    public Movie(String id, String title) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Movie id is required");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Movie title is required");
        }
        this.id = id;
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}
