package kz.amixady.boarbin.slug.domain.exception;

public class SlugPoolExhaustedException extends RuntimeException {

    public SlugPoolExhaustedException() {
        super("No available slugs in the pool");
    }
}