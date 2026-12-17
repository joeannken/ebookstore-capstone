package com.ebookstore.controller;

import com.ebookstore.dto.GiftPointsDTO;
import com.ebookstore.service.GiftPointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gift-points")
@RequiredArgsConstructor
@Tag(name = "Loyalty & Gift Points", description = "Gift points balance and checkout discount calculations")
@SecurityRequirement(name = "BearerAuth")
public class GiftPointsController {

    private final GiftPointsService giftPointsService;

    private Long resolveUserId(Authentication auth, Long headerUserId) {
        if (headerUserId != null) return headerUserId;
        if (auth != null && auth.getCredentials() instanceof Long) {
            return (Long) auth.getCredentials();
        }
        return 1L;
    }

    @GetMapping
    @Operation(summary = "Get current loyalty points balance and monetary discount value")
    public ResponseEntity<GiftPointsDTO> getPointsBalance(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(giftPointsService.getBalance(userId));
    }
}
