package com.hush0k.shareRoute.media;

/** Логическая папка в бакете + размеры сжатия (0 = значения по умолчанию из media.image.*). */
public enum ImageFolder {
    POSTS("posts", 0, 0),
    ROUTES("routes", 0, 0),
    /** Аватарки маленькие: full 512 px, thumb 128 px. */
    AVATARS("avatars", 512, 128);

    private final String path;
    private final int fullMaxSize;
    private final int thumbMaxSize;

    ImageFolder(String path, int fullMaxSize, int thumbMaxSize) {
        this.path = path;
        this.fullMaxSize = fullMaxSize;
        this.thumbMaxSize = thumbMaxSize;
    }

    public String path() {
        return path;
    }

    public int fullMaxSize() {
        return fullMaxSize;
    }

    public int thumbMaxSize() {
        return thumbMaxSize;
    }
}
