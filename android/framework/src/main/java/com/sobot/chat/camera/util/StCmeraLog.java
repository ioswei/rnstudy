package com.sobot.chat.camera.util;

import com.troy.Trojan;

public class StCmeraLog {

    public static final Trojan trojan = Trojan.Companion.getFactory(StCmeraLog.class);

    public static void i(String tag, String msg) {
        trojan.debug(msg);
    }

    public static void v(String tag, String msg) {
        trojan.debug(msg);
    }

    public static void d(String tag, String msg) {
        trojan.debug(msg);
    }

    public static void e(String tag, String msg) {
        trojan.debug(msg);
    }

    public static void i(String msg) {
        trojan.debug(msg);
    }
}
