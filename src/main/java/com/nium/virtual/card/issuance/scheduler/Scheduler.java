package com.nium.virtual.card.issuance.scheduler;

import com.nium.virtual.card.issuance.service.CardService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class Scheduler {
    private final CardService cardService;

    public Scheduler(CardService cardService) {
        this.cardService = cardService;
    }

    @Scheduled(cron = "${schedule.updateCardStatus:0 0 * * *}")
    @SchedulerLock(name = "updateCardStatus")
    public void updateCardStatus() {
        cardService.updateCardStatus();
    }
}
