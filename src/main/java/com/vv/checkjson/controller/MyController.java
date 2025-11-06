package com.vv.checkjson.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vv.checkjson.service.PromotionValidatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promo")
public class MyController {

    private final PromotionValidatorService validator;

    public MyController(PromotionValidatorService validator) {
        this.validator = validator;
    }

    /** POST /api/promo/validate — send your JSON body to validate against the schema */
    @PostMapping(path = "/validate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> validate(@RequestBody JsonNode body) {
        List<String> errors = validator.validate(body);

        if (errors.size() == 1 && "OK".equals(errors.get(0))) {
            return ResponseEntity.ok(Map.of(
                    "status", "OK",
                    "message", "Payload matches schema"
                                           ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "status", "INVALID",
                "errors", errors,
                "errorCount", errors.size()
                                                      ));
    }
}
