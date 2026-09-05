package com.smartcoffee.modules.promotion.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.modules.promotion.application.PromotionEligibilityService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/promotions")
public class PromotionController {
    private final PromotionEligibilityService service;

    public PromotionController(PromotionEligibilityService s) {
        service = s;
    }

    @PostMapping("/validate")
    public ApiResponse<PromotionResponse> validate(@Valid @RequestBody PromotionValidationRequest q) {
        return ApiResponse.ok(service.validate(q), CorrelationContext.requestId());
    }
}
