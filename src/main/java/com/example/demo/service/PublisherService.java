package com.example.demo.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.example.demo.event.PersonCreatedEvent;
import com.example.demo.event.PersonRequestEvent;
import com.example.demo.model.Person;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class PublisherService {

    private final ApplicationEventPublisher publisher;

    public void publishPersonRequest(String name) {
        publisher.publishEvent(new PersonRequestEvent(name));
    }

    public void publishPersonCreated(Person person) {
        publisher.publishEvent(new PersonCreatedEvent(person));
    }
}
