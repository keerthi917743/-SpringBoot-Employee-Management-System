package com.example.demo.notification;

import com.example.demo.overtime.OvertimeSettledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class SmsNotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmsNotificationListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendSettlementSms(OvertimeSettledEvent event) {
        try {
            LOGGER.info(
                    "SMS notification queued for workerId={}, phone={}, month={}, payout={}",
                    event.getWorkerId(),
                    event.getWorkerPhone(),
                    event.getSettlementMonth(),
                    event.getTotalPayout()
            );
        } catch (RuntimeException exception) {
            LOGGER.warn(
                    "SMS notification failed after settlement commit for workerId={}. Queue retry manually.",
                    event.getWorkerId(),
                    exception
            );
        }
    }
}
