package com.example.demo.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.example.demo.event.PersonCreatedEvent;
import com.example.demo.event.PersonRequestEvent;
import com.example.demo.model.Person;
import com.example.demo.repository.PersonRepository;

import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;


@Log4j2
@AllArgsConstructor
@Component
public class PersonEventListener {

    private final PersonRepository repository;
    private final PublisherService publisherService;
    private final PlatformTransactionManager transactionManager;

    @Async("taskExecutor")
    // @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMPLETION)
    // @Transactional
    // @EventListener
    public void handleRequest(PersonRequestEvent event) {
        log.info("Listenter PersonRequestEvent [{}]: Start for name={}", 
            TransactionSynchronizationManager.getCurrentTransactionName(), event.getName());

        final var def = new DefaultTransactionDefinition();
        def.setName(this.getClass().getSimpleName() + ".handleRequest");
        final TransactionStatus tx1 = transactionManager.getTransaction(def);

        final var txId = TransactionSynchronizationManager.getCurrentTransactionName();

        try{
            final var person = repository.save(new Person(event.getName()));

            publisherService.publishPersonCreated(person);

            log.info("Listenter PersonRequestEvent [{}]: Created Person with id={}", txId, person.getId());
            if(true) throw new RuntimeException("Test exception from PersonEventListener.handleRequest");

            transactionManager.commit(tx1);
        }catch(Exception ex) {
            log.info("Listenter PersonRequestEvent [{}]: error handling", txId);
            transactionManager.rollback(tx1);
        }

        log.info("Listenter PersonRequestEvent [{}]: Ended", txId);
    }


    @Async("taskExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMPLETION)
    // @Transactional
    // @EventListener
    public void handle(PersonCreatedEvent event) {
        final var txId = TransactionSynchronizationManager.getCurrentTransactionName();

        log.info("Listenter PersonCreatedEvent [{}]: Start for name={}", txId, event.getPerson().getName());

        final var jr = repository.save(
            new Person(event.getPerson().getName() + " Jr."));

        log.info("Listenter PersonCreatedEvent [{}]: Ended with id={}", txId, jr.getId());
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void handleCommit(PersonCreatedEvent event) {
        log.info("Listenter PersonCreatedEvent: handle commit");
    }

    @Async("taskExecutor")
    @TransactionalEventListener(phase=TransactionPhase.AFTER_ROLLBACK)
    public void handleRollback(PersonCreatedEvent event) {
        log.info("Listenter PersonCreatedEvent: handle rollback");
    }

}
