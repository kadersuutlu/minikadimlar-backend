package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AiAnonymizerUtil;
import com.juniorscenter.minikadimlar.service.abstracts.CalendarService;
import com.juniorscenter.minikadimlar.service.abstracts.RecapService;
import com.juniorscenter.minikadimlar.service.dtos.requests.calendar.CalendarToolRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.function.Function;

@Configuration
public class ChatToolsConfig {

    private final CalendarService calendarService;
    private final RecapService recapService;

    public ChatToolsConfig(CalendarService calendarService, RecapService recapService) {
        this.calendarService = calendarService;
        this.recapService = recapService;
    }

    @Bean
    @Description("Bebeğin belirtilen tarihteki (yyyy-MM-dd) tüm günlük aktivitelerini (uyku, beslenme, bez, randevu, sağlık kayıtları, boy/kilo) getirir.")
    public Function<CalendarToolRequest, CalendarDayResponse> getDailyCalendarSummary() {
        return request -> {

            LocalDate localDate = LocalDate.parse(request.date());
            Date targetDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

            CalendarDayResponse rawData = calendarService.getDay(request.babyId(), targetDate);

            return AiAnonymizerUtil.anonymizeCalendar(rawData);
        };
    }

    @Bean
    @Description("Bebeğin son N aydaki gelişim, kilo, boy, beslenme ve uyku istatistiklerini getirir.")
    public Function<QuarterlyRecapRequest, QuarterlyRecapResponse> getQuarterlyRecap() {
        return request -> {
            int months = (request.months() != null) ? request.months() : 3;
            QuarterlyRecapResponse rawData = recapService.getQuarterlyRecap(request);
            return AiAnonymizerUtil.anonymizeRecap(rawData);
        };
    }
}