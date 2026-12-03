package com.yumigo.dto.payment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentEntity {

    private String id;

    @JsonProperty("entity")
    private String entityType;

    @JsonProperty("amount")
    private Long amount;

    private String currency;

    private String status;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("invoice_id")
    private String invoiceId;

    @JsonProperty("international")
    private Boolean international;

    @JsonProperty("method")
    private String method;

    @JsonProperty("amount_refunded")
    private Long amountRefunded;

    @JsonProperty("refund_status")
    private String refundStatus;

    private Boolean captured;

    private String description;

    private String email;

    private String contact;

    @JsonProperty("error_code")
    private String errorCode;

    @JsonProperty("error_description")
    private String errorDescription;

    @JsonProperty("error_reason")
    private String errorReason;

    @JsonProperty("created_at")
    private Long createdAt;

    private Map<String, String> notes;
}