package com.sisyphe.framework;

/**
 * Created by Administrator on 2018/1/19.
 */
public class Event {
    private final String language;
    public int flag;
    public String data;

    public Event(int flag, String data, String language) {
        this.flag = flag;
        this.data = data;
        this.language = language;
    }

    public int getFlag() {
        return flag;
    }

    public String getData() {
        return data;
    }

    public String getLanguage() {
        return language;
    }
}
