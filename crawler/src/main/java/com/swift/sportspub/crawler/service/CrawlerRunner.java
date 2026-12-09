package com.swift.sportspub.crawler.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * local 프로필 기동 시 즉시 동기화.
 * <p>
 * 기본: 당월 + 익월.<br>
 * 임시 백필: {@code crawler.backfill-months=2026-09,2026-10,2026-11}
 * (환경변수 {@code CRAWLER_BACKFILL_MONTHS} 동일)
 */
@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class CrawlerRunner implements ApplicationRunner {

    private final MatchSyncService matchSyncService;

    @Value("${crawler.backfill-months:}")
    private String backfillMonths;

    @Override
    public void run(ApplicationArguments args) {
        List<YearMonth> months = parseBackfillMonths(backfillMonths);
        if (!months.isEmpty()) {
            log.info("[local] 백필 동기화 시작: {}", months);
            for (YearMonth month : months) {
                matchSyncService.syncMonth(month.getYear(), month.getMonthValue());
            }
            log.info("[local] 백필 동기화 완료: {}개월", months.size());
            return;
        }

        log.info("[local] 앱 시작 시 즉시 동기화 실행 (당월+익월)");
        matchSyncService.syncCurrentAndNextMonth();
    }

    static List<YearMonth> parseBackfillMonths(String raw) {
        List<YearMonth> months = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return months;
        }
        for (String part : raw.split(",")) {
            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }
            months.add(YearMonth.parse(token));
        }
        return months;
    }
}
