package com.nivethan.sparta.exactonline.controller;

import com.nivethan.sparta.exactonline.service.ExactOnlineFinanceService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/finance")
@RequiredArgsConstructor
public class ExactOnlineFinanceController {

  private final ExactOnlineFinanceService financeService;

  /**
   * Retrieves General Ledger Accounts for a specific division.
   * Requires the X-User-Id header to be present to route the correct tokens.
   *
   * @param division The Exact Online division identifier.
   * @return ResponseEntity containing the JSON data.
   */
  @GetMapping(value = "/glaccounts", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<@NonNull String> getGLAccounts(@RequestParam("division") String division) {

    log.info("Received request to fetch GL Accounts for division: {}", division);

    // Not: The UserIdFilter automatically handles the X-User-Id extraction
    // The ExactOnlineInterceptor automatically handles the 401 retries
    String data = financeService.getGeneralLedgerAccounts(division);

    log.info("Successfully fetched GL Accounts for division: {}", division);
    return ResponseEntity.ok(data);
  }

  @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<@NonNull String> getMeInfo() {
    log.info("Fetching Current 'Me' data to find Division ID");
    String data = financeService.getCurrentMeData();
    return ResponseEntity.ok(data);
  }
}
