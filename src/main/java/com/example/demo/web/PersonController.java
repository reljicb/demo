package com.example.demo.web;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Person;
import com.example.demo.repository.PersonRepository;
import com.example.demo.service.PublisherService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PublisherService publisherService;
    private final PersonRepository repository;

    public PersonController(PublisherService publisherService, PersonRepository repository) {
        this.publisherService = publisherService;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<String> create(@RequestParam(required = false) String name,
                                         @RequestBody(required = false) Map<String, String> body) {
        log.info("Controller: Start request on /api/persons for name={} and body={}", name, body);

        String actualName = name;
        if ((actualName == null || actualName.isBlank()) && body != null) {
            actualName = body.get("name");
        }
        if (actualName == null || actualName.isBlank()) {
            return ResponseEntity.badRequest().body("Missing 'name' parameter or JSON body {\"name\":...}");
        }
        
        publisherService.publishPersonRequest(actualName);

        log.info("Controller: End for name={}", actualName);
        return ResponseEntity.accepted().body("Person creation published for name=" + actualName);
    }

    @GetMapping
    public List<Person> list() {
        return repository.findAll();
    }
}
