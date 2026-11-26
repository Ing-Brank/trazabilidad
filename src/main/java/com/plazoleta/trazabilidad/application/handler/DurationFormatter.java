package com.plazoleta.trazabilidad.application.handler;

final class DurationFormatter {

    private DurationFormatter() {
    }

    /** 3725 -> "1 h 2 min 5 s". Devuelve null si no hay valor. */
    static String format(Long totalSeconds) {
        if (totalSeconds == null) {
            return null;
        }
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return hours + " h " + minutes + " min " + seconds + " s";
        }
        if (minutes > 0) {
            return minutes + " min " + seconds + " s";
        }
        return seconds + " s";
    }
}
