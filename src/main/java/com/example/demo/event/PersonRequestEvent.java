package com.example.demo.event;

import lombok.AllArgsConstructor;
import lombok.Value;

@AllArgsConstructor
@Value
public class PersonRequestEvent {

    private final String name;
}
