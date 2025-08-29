package com.example.bfhl;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String regNo;
    private String pickedQuestion;

    @Column(length = 4000)
    private String finalQuery;

    @Column(length = 1000)
    private String webhookUrl;

    private String accessTokenMasked;
    private Integer httpStatus;

    @Column(length = 4000)
    private String responseBody;

    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public String getPickedQuestion() { return pickedQuestion; }
    public void setPickedQuestion(String pickedQuestion) { this.pickedQuestion = pickedQuestion; }

    public String getFinalQuery() { return finalQuery; }
    public void setFinalQuery(String finalQuery) { this.finalQuery = finalQuery; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    public String getAccessTokenMasked() { return accessTokenMasked; }
    public void setAccessTokenMasked(String accessTokenMasked) { this.accessTokenMasked = accessTokenMasked; }

    public Integer getHttpStatus() { return httpStatus; }
    public void setHttpStatus(Integer httpStatus) { this.httpStatus = httpStatus; }

    public String getResponseBody() { return responseBody; }
    public void setResponseBody(String responseBody) { this.responseBody = responseBody; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
