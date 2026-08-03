package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AiAnonymizerUtil;
import com.juniorscenter.minikadimlar.service.abstracts.CalendarService;
import com.juniorscenter.minikadimlar.service.abstracts.RecapService;
import com.juniorscenter.minikadimlar.service.dtos.requests.calendar.CalendarToolRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.function.Function;


@Configuration
public class ChatToolsConfig {


    private final CalendarService calendarService;
    private final RecapService recapService;


    public ChatToolsConfig(
            CalendarService calendarService,
            RecapService recapService
    ) {
        this.calendarService = calendarService;
        this.recapService = recapService;
    }



    @Bean
    public ToolCallback getDailyCalendarSummary() {

        Function<CalendarToolRequest, CalendarDayResponse> function =
                request -> {

                    LocalDate localDate = LocalDate.parse(request.date());

                    Date targetDate =
                            Date.from(
                                    localDate
                                            .atStartOfDay(ZoneId.systemDefault())
                                            .toInstant()
                            );


                    CalendarDayResponse data =
                            calendarService.getDay(
                                    request.babyId(),
                                    targetDate
                            );


                    return AiAnonymizerUtil.anonymizeCalendar(data);
                };


        return FunctionToolCallback
                .builder(
                        "getDailyCalendarSummary",
                        function
                )
                .description(
                        "Bebeğin belirtilen tarihteki günlük aktivitelerini getirir. Uyku, beslenme, bez, randevu, sağlık ve gelişim bilgileri içerir."
                )
                .inputType(CalendarToolRequest.class)
                .build();
    }




    @Bean
    public ToolCallback getQuarterlyRecap() {


        Function<QuarterlyRecapRequest, QuarterlyRecapResponse> function =
                request -> {

                    QuarterlyRecapResponse data =
                            recapService.getQuarterlyRecap(request);


                    return AiAnonymizerUtil.anonymizeRecap(data);
                };


        return FunctionToolCallback
                .builder(
                        "getQuarterlyRecap",
                        function
                )
                .description(
                        "Bebeğin son aylardaki gelişim, kilo, boy, beslenme ve uyku istatistiklerini getirir."
                )
                .inputType(QuarterlyRecapRequest.class)
                .build();
    }

}