package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.BillingResponseDTO;

import com.supermarket.supermarket_backend.service.BillingService;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // POST - Checkout and generate bill
    @PostMapping("/checkout/{customerId}")
    public ResponseEntity<BillingResponseDTO> checkout(
            @PathVariable @NotBlank String customerId) {

        BillingResponseDTO response =
                billingService.checkout(customerId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET - Retrieve bill by ID
    @GetMapping("/{billingId}")
    public ResponseEntity<BillingResponseDTO> getBillById(
            @PathVariable @Positive Long billingId) {

        return ResponseEntity.ok(
                billingService.getBillById(billingId)
        );
    }

    // GET - Retrieve customer's billing history
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BillingResponseDTO>>
    getBillingHistory(
            @PathVariable @NotBlank String customerId) {

        return ResponseEntity.ok(
                billingService.getBillingHistory(customerId)
        );
    }
}