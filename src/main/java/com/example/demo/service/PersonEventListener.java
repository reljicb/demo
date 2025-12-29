package com.example.demo.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.example.demo.event.PersonCreatedEvent;
import com.example.demo.event.PersonRequestEvent;
import com.example.demo.model.Person;
import com.example.demo.repository.PersonRepository;

import org.springframework.context.event.EventListener;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;


@Log4j2
@AllArgsConstructor
@Component
public class PersonEventListener {

    private final PersonRepository repository;
    private final PublisherService publisherService;

    @Async("taskExecutor")
    // @Transactional
    // @TransactionalEventListener
    @EventListener
    public void handleRequest(PersonRequestEvent event) {
        log.info("Listenter PersonRequestEvent: Start for name={}", event.getName());

        final var person = repository.save(new Person(event.getName()));

        publisherService.publishPersonCreated(person);

        log.info("Listenter PersonRequestEvent: Ended with id={}", person.getId());
    }


    @Async("taskExecutor")
    // @Transactional
    // @TransactionalEventListener(phase=TransactionalEventListener.Phase.AFTER_COMMIT)
    @EventListener
    public void handle(PersonCreatedEvent event) {
        log.info("Listenter PersonCreatedEvent: Start for name={}", event.getPerson().getName());

        final var jr = repository.save(
            new Person(event.getPerson().getName() + " Jr."));

        log.info("Listenter PersonCreatedEvent: Ended with id={}", jr.getId());
    }
}
