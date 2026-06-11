package ru.itmo.wp.model.dto;

public class SendTalkDto {
    private String targetUserId;
    private String text;

    public SendTalkDto() {
    }

    public SendTalkDto(String targetUserId, String text) {
        this.targetUserId = targetUserId;
        this.text = text;
    }

    public String getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(String targetUserId) {
        this.targetUserId = targetUserId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}