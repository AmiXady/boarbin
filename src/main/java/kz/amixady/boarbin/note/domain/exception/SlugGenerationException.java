package kz.amixady.boarbin.note.domain.exception;

public class SlugGenerationException extends RuntimeException {

    private SlugGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public static SlugGenerationException exhaustedAttempts(int maxAttempts, Throwable cause) {
        return new SlugGenerationException("Failed to generate unique slug after "
                + maxAttempts + " attempts", cause);
    }
}