package com.juniorscenter.minikadimlar.core.utils;

import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;

public class AiAnonymizerUtil {
    public static String sanitizeInput(String text) {
        if (text == null) return "";
        String cleaned = text
                .replaceAll("(?i)system instruction", "")
                .replaceAll("(?i)ignore previous instructions", "")
                .trim();
        return cleaned.length() > 500 ? cleaned.substring(0, 500) : cleaned;
    }

    public static CalendarDayResponse anonymizeCalendar(CalendarDayResponse response) {
        if (response == null) return null;
        return new CalendarDayResponse(0L, response.date(), response.items());
    }

    public static QuarterlyRecapResponse anonymizeRecap(QuarterlyRecapResponse response) {
        if (response == null) return null;
        return new QuarterlyRecapResponse(
                0L,
                "Gelişim Özeti",
                response.periodStart(),
                response.periodEnd(),
                response.sleepDays(),
                response.sleepText(),
                response.totalFedMl(),
                response.totalFedText(),
                response.totalFedHour(),
                response.totalFedHourText(),
                response.weightGainKg(),
                response.weightGainText(),
                response.heightGainCm(),
                response.heightGainText()
        );
    }
}
