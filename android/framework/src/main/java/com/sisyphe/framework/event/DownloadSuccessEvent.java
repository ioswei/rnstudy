package com.sisyphe.framework.event;

public class DownloadSuccessEvent {

    private final String path;

    public DownloadSuccessEvent(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
