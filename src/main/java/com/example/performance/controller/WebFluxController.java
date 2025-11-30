package com.example.performance.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
public class WebFluxController {

  @GetMapping("/webflux")
  public Mono<ResponseEntity<String>> handleRequest(@RequestParam("query") String query) {
    // sleep 1000ms for non-blocking simulation
    return Mono.delay(java.time.Duration.ofMillis(1000))
        .map(tick -> ResponseEntity.ok("Response for query: " + query));
  }
}
