package com.vv.checkjson.service;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ArticlePromotion {

    private static final ObjectMapper M = new ObjectMapper();

    // Minimal schema: enforce true booleans, numeric thresholds, and non-empty strings
    private static final String SCHEMA_JSON = """
        {
          "$schema": "http://json-schema.org/draft-07/schema#",
          "type": "object",
          "required": [
            "isSEOReady",
            "isReadabilityFine",
            "internalLinksNumber",
            "charactersCount",
            "title",
            "tagline"
          ],
          "properties": {
            "isSEOReady": { "type": "boolean", "const": true },
            "isReadabilityFine": { "type": "boolean", "const": true },
            "internalLinksNumber": { "type": "integer", "minimum": 4 },
            "charactersCount": { "type": "integer", "minimum": 3001 },
            "title": { "type": "string", "minLength": 1 },
            "tagline": { "type": "string", "minLength": 1 }
          },
          "additionalProperties": true
        }
        """;

    private static final SchemaValidatorsConfig CFG;
    private static final JsonSchema SCHEMA;

    static {
        SchemaValidatorsConfig cfg = new SchemaValidatorsConfig();
        cfg.setFailFast(false);
        CFG = cfg;

        try {
            JsonNode schemaNode = M.readTree(SCHEMA_JSON);
            JsonSchemaFactory f = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            SCHEMA = f.getSchema(schemaNode, CFG);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize schema", e);
        }
    }

    private ArticlePromotion() {}

    /**
     * Validate JSON string against the embedded schema.
     * @return list of validation error messages, or ["OK"] if valid.
     */
    public static List<String> validate(String json) {
        List<String> out = new ArrayList<>(4);

        final JsonNode root;
        try {
            root = M.readTree(json);
        } catch (Exception e) {
            out.add("Invalid JSON payload");
            return out;
        }

        Set<ValidationMessage> errors = SCHEMA.validate(root);
        if (errors.isEmpty()) {
            out.add("OK");
            return out;
        }

        for (ValidationMessage vm : errors) {
            // networknt message already includes the instance path
            out.add(vm.getMessage());
        }
        return out;
    }

    public static void main(String[] args) {
        // ✅ Compliant example
        String okJson = """
        {
          "isSEOReady": true,
          "isReadabilityFine": true,
          "internalLinksNumber": 5,
          "charactersCount": 3500,
          "title": "How to Tune Your Spring Boot App for Production",
          "tagline": "A practical checklist for real-world deployments",
          "extra": { "anything": "allowed" }
        }
        """;

        // ❌ Non-compliant example (multiple issues on purpose)
        String badJson = """
        {
          "isSEOReady": false,
          "isReadabilityFine": true,
          "internalLinksNumber": 3,
          "charactersCount": 2999,
          "title": "",
          "tagline": ""
        }
        """;

        System.out.println("=== VALIDATION: okJson ===");
        ArticlePromotion.validate( okJson ).forEach( System.out::println );

        System.out.println("\n=== VALIDATION: badJson ===");
        ArticlePromotion.validate( badJson ).forEach( System.out::println );
    }

}
