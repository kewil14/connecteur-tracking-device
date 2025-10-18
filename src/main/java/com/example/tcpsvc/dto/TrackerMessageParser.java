package com.example.tcpsvc.dto;

public class TrackerMessageParser {

    public static class ParsedMessage {
        private final String protocol;
        private final String imei;
        private final String type;
        private final String command;
        private final String[] params;

        public ParsedMessage(String protocol, String imei, String type, String command, String[] params) {
            this.protocol = protocol;
            this.imei = imei;
            this.type = type;
            this.command = command;
            this.params = params;
        }

        public String getProtocol() { return protocol; }
        public String getImei() { return imei; }
        public String getType() { return type; }
        public String getCommand() { return command; }
        public String[] getParams() { return params; }
    }

    /**
     * Parse un message du type : [3G*8800000015*00D*LK,50,100,100]
     * Retourne null si ne correspond pas.
     */
    public static ParsedMessage parse(String raw) {
        if (raw == null) return null;
        raw = raw.trim();
        // Accepte avec ou sans crochets
        if (raw.startsWith("[") && raw.endsWith("]")) {
            raw = raw.substring(1, raw.length() - 1);
        }
        // Exemple attendu : 3G*8800000015*00D*LK,50,100,100
        String[] parts = raw.split("\\*", 4);
        if (parts.length < 4) {
            return null;
        }
        String protocol = parts[0];
        String imei = parts[1];
        String type = parts[2];
        String remainder = parts[3]; // ex: LK,50,100,100
        String command;
        String[] params = new String[0];
        if (remainder.contains(",")) {
            String[] rparts = remainder.split(",", -1);
            command = rparts[0];
            if (rparts.length > 1) {
                params = new String[rparts.length - 1];
                System.arraycopy(rparts, 1, params, 0, params.length);
            }
        } else {
            command = remainder;
        }
        return new ParsedMessage(protocol, imei, type, command, params);
    }
}
