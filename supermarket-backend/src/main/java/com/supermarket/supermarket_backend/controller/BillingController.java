
package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.BillingResponseDTO;
import com.supermarket.supermarket_backend.service.BillingService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // CUSTOMER - Checkout
    @PostMapping("/checkout")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BillingResponseDTO> checkout(
            Authentication authentication) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        billingService.checkout(authentication.getName())
                );
    }

    // CUSTOMER - View own billing history
    @GetMapping("/my-history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<BillingResponseDTO>> getMyBillingHistory(
            Authentication authentication) {

        return ResponseEntity.ok(
                billingService.getBillingHistory(
                        authentication.getName()
                )
        );
    }

    // CUSTOMER - View own bill
    @GetMapping("/my-bill/{billingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BillingResponseDTO> getMyBill(
            @PathVariable Long billingId,
            Authentication authentication) {

        return ResponseEntity.ok(
                billingService.getBillForCustomer(
                        billingId,
                        authentication.getName()
                )
        );
    }

    // ADMIN - View any bill
    @GetMapping("/admin/{billingId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BillingResponseDTO> getBillById(
            @PathVariable Long billingId) {

        return ResponseEntity.ok(
                billingService.getBillById(billingId)
        );
    }

    // ADMIN - View all bills
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BillingResponseDTO>> getAllBillingHistory() {

        return ResponseEntity.ok(
                billingService.getAllBillingHistory()
        );
    }
}