package com.example.demo.event;

import com.example.demo.model.Person;

import lombok.AllArgsConstructor;
import lombok.Value;

@AllArgsConstructor
@Value
public class PersonCreatedEvent {
    private final Person person;
}
