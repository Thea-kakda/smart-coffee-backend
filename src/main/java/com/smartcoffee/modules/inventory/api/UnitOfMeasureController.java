package com.smartcoffee.modules.inventory.api;

import com.smartcoffee.common.api.ApiResponse;
import com.smartcoffee.common.context.CorrelationContext;
import com.smartcoffee.modules.inventory.persistence.UnitOfMeasureRepository;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/units-of-measure")
public class UnitOfMeasureController {
    private final UnitOfMeasureRepository units;

    public UnitOfMeasureController(UnitOfMeasureRepository u) {
        units = u;
    }

    @GetMapping
    public ApiResponse<List<UnitOfMeasureResponse>> list() {
        return ApiResponse.ok(
                units.findByActiveTrueOrderByTypeAscCodeAsc().stream().map(x -> new UnitOfMeasureResponse(x.id(),
                        x.code(), x.name(), x.type().name(), x.decimalScale(), x.factor(), x.baseUnit())).toList(),
                CorrelationContext.requestId());
    }
}
