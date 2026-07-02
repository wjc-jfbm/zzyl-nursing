package com.zzyl.aiconsult.controller;

import com.zzyl.aiconsult.domain.AiConsultMessage;
import com.zzyl.aiconsult.service.IAiConsultService;
import com.zzyl.common.core.controller.BaseController;
import com.zzyl.common.core.domain.AjaxResult;
import com.zzyl.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI咨询Controller
 *
 * @author zzyl
 * @date 2026-07-02
 */
@RestController
@RequestMapping("/aiconsult")
public class AiConsultController extends BaseController
{
    @Autowired
    private IAiConsultService aiConsultService;

    /**
     * 发送消息，获取AI回复
     */
    @PostMapping("/chat")
    public AjaxResult chat(@RequestBody AiConsultMessage message)
    {
        Long userId = SecurityUtils.getUserId();
        AiConsultMessage reply = aiConsultService.chat(message, userId);
        return success(reply);
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/history")
    public AjaxResult getHistory()
    {
        Long userId = SecurityUtils.getUserId();
        List<AiConsultMessage> history = aiConsultService.getHistory(userId);
        return success(history);
    }

    /**
     * 清空对话历史
     */
    @DeleteMapping("/history")
    public AjaxResult clearHistory()
    {
        Long userId = SecurityUtils.getUserId();
        aiConsultService.clearHistory(userId);
        return success();
    }
}
