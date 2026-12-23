package com.example.receipts.infra;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public final class InfraiClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private final String apiKey;
    private final HttpClient http;

    public final EmailNamespace email = new EmailNamespace();

    public InfraiClient(String apiKey) {
        this.apiKey = apiKey;
        this.http = HttpClient.newHttpClient();
    }

    public final class EmailNamespace {
        public SendEmailData send(String payloadJson, String idempotencyKey) {
            return postEmailSend(payloadJson, idempotencyKey);
        }
    }

    private SendEmailData postEmailSend(String payloadJson, String idempotencyKey) {
        int attempt = 0;
        while (true) {
            attempt++;
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(BASE_URL + "/v1/email/send"))
                        .timeout(Duration.ofSeconds(20))
                        .header("Authorization", "Bearer " + apiKey)
                        .header("Content-Type", "application/json")
                        .header("Idempotency-Key", idempotencyKey)
                        .method("POST", HttpRequest.BodyPublishers.ofString(payloadJson, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                Envelope envelope = Envelope.parse(response.body());
                if (!envelope.ok) {
                    throw new InfraiException(envelope.errorCode, envelope.errorHint, response.statusCode());
                }
                return new SendEmailData(envelope.messageId, envelope.metadataJson);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException("Email request failed", e);
            } catch (InfraiException e) {
                if (e.statusCode() == 429 && attempt < 4) {
                    sleep(backoffMillis(attempt));
                    continue;
                }
                throw e;
            }
        }
    }

    private static long backoffMillis(int attempt) {
        return (long) (250L * Math.pow(2, attempt - 1));
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private static final class Envelope {
        private final boolean ok;
        private final String messageId;
        private final String errorCode;
        private final String errorHint;
        private final String metadataJson;

        private Envelope(boolean ok, String messageId, String errorCode, String errorHint, String metadataJson) {
            this.ok = ok;
            this.messageId = messageId;
            this.errorCode = errorCode;
            this.errorHint = errorHint;
            this.metadataJson = metadataJson;
        }

        static Envelope parse(String json) {
            boolean ok = json.contains("\"ok\":true");
            String messageId = Json.pickString(json, "message_id");
            String errorCode = Json.pickNestedString(json, "error", "code");
            String errorHint = Json.pickNestedString(json, "error", "hint");
            String metadata = Json.pickObject(json, "metadata");
            return new Envelope(ok, messageId, errorCode, errorHint, metadata);
        }
    }

    private static final class Json {
        static String pickString(String json, String field) {
            String token = "\"" + field + "\":\"";
            int start = json.indexOf(token);
            if (start < 0) {
                return null;
            }
            int valueStart = start + token.length();
            int valueEnd = json.indexOf('"', valueStart);
            if (valueEnd < 0) {
                return null;
            }
            return json.substring(valueStart, valueEnd);
        }

        static String pickNestedString(String json, String objectField, String field) {
            String object = pickObject(json, objectField);
            if (object == null) {
                return null;
            }
            return pickString(object, field);
        }

        static String pickObject(String json, String field) {
            String token = "\"" + field + "\":";
            int start = json.indexOf(token);
            if (start < 0) {
                return null;
            }
            int braceStart = json.indexOf('{', start + token.length());
            if (braceStart < 0) {
                return null;
            }
            int depth = 0;
            for (int i = braceStart; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        return json.substring(braceStart, i + 1);
                    }
                }
            }
            return null;
        }
    }

    public static final class SendEmailData {
        private final String messageId;
        private final String metadataJson;

        public SendEmailData(String messageId, String metadataJson) {
            this.messageId = messageId;
            this.metadataJson = metadataJson;
        }

        public String messageId() {
            return messageId;
        }

        public String metadataJson() {
            return metadataJson;
        }
    }
}
