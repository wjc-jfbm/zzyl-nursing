package com.zzyl.aiconsult.domain;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI咨询消息实体
 *
 * @author zzyl
 * @date 2026-07-02
 */
public class AiConsultMessage
{
    /** 消息角色: user / assistant */
    private String role;

    /** 消息内容 */
    private String content;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 对话历史（请求时使用） */
    private List<AiConsultMessage> history;

    public AiConsultMessage() {}

    public AiConsultMessage(String role, String content) {
        this.role = role;
        this.content = content;
        this.createTime = LocalDateTime.now();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public List<AiConsultMessage> getHistory() {
        return history;
    }

    public void setHistory(List<AiConsultMessage> history) {
        this.history = history;
    }
}
