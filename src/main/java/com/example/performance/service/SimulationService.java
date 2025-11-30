package com.example.performance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SimulationService {

  private static final Logger log = LoggerFactory.getLogger(SimulationService.class);

  public String performBlockingOperation(String query) {
    Thread t = Thread.currentThread();
    log.info("Start blocking op, query='{}', threadName='{}', isVirtual={}", query, t.getName(), t.isVirtual());
    try {
      Thread.sleep(1000); // Simulate a blocking operation
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    return "Processed: " + query;
  }
}
