package com.zzyl.aiconsult.service;

import com.zzyl.aiconsult.domain.AiConsultMessage;
import java.util.List;

/**
 * AI咨询Service接口
 *
 * @author zzyl
 * @date 2026-07-02
 */
public interface IAiConsultService
{
    /**
     * 发送消息并获取AI回复
     *
     * @param message 用户消息
     * @param userId 用户ID
     * @return AI回复消息
     */
    AiConsultMessage chat(AiConsultMessage message, Long userId);

    /**
     * 获取对话历史
     *
     * @param userId 用户ID
     * @return 对话历史列表
     */
    List<AiConsultMessage> getHistory(Long userId);

    /**
     * 清空对话历史
     *
     * @param userId 用户ID
     */
    void clearHistory(Long userId);
}
