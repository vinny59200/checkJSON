package com.vv.checkjson.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromotionValidatorService {

    private static final ObjectMapper M = new ObjectMapper();

    /** Validate a raw JSON string. Returns ["OK"] if valid, otherwise the list of errors. */
    public List<String> validate(String json) {
        return ArticlePromotion.validate( json );
    }

    /** Convenience overload if your controller receives a JsonNode. */
    public List<String> validate(JsonNode node) {
        try {
            return ArticlePromotion.validate( M.writeValueAsString( node ) );
        } catch (Exception e) {
            return List.of("Invalid JSON payload");
        }
    }

    public boolean isValid(String json) {
        List<String> res = validate(json);
        return res.size() == 1 && "OK".equals(res.get(0));
    }
}
