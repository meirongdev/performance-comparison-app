package com.example.performance.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.performance.service.SimulationService;

@RestController
public class MvcController {

  private final SimulationService simulationService;

  public MvcController(SimulationService simulationService) {
    this.simulationService = simulationService;
  }

  @GetMapping("/mvc")
  public String blockingOperation(@RequestParam("query") String query) {
    return simulationService.performBlockingOperation(query);
  }
}
