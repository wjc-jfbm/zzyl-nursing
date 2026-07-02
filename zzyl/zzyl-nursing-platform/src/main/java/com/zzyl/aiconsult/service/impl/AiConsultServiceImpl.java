package com.zzyl.aiconsult.service.impl;

import com.zzyl.aiconsult.domain.AiConsultMessage;
import com.zzyl.aiconsult.service.IAiConsultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * AI咨询Service实现
 * 支持 DeepSeek / OpenAI 兼容的 LLM API
 *
 * @author zzyl
 * @date 2026-07-02
 */
@Service
public class AiConsultServiceImpl implements IAiConsultService
{
    private static final Logger log = LoggerFactory.getLogger(AiConsultServiceImpl.class);

    /** 对话历史缓存：userId -> 消息列表 */
    private final Map<Long, List<AiConsultMessage>> conversationCache = new ConcurrentHashMap<>();

    /** 每个用户最大保留的历史消息条数 */
    private static final int MAX_HISTORY_SIZE = 50;

    /** LLM API 地址 */
    @Value("${aiconsult.api.url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;

    /** LLM API Key */
    @Value("${aiconsult.api.key:}")
    private String apiKey;

    /** LLM 模型名称 */
    @Value("${aiconsult.api.model:deepseek-chat}")
    private String model;

    /** 系统提示词 */
    @Value("${aiconsult.system.prompt:你是小智，一个专业的护理咨询AI助手。你精通护理学知识，能够为护理人员提供专业建议，帮助解答护理相关问题。请用中文回答，保持专业、友善的语气。}")
    private String systemPrompt;

    private final RestTemplate restTemplate;

    public AiConsultServiceImpl() {
        this.restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);  // 连接超时10s
        factory.setReadTimeout(60000);     // 读取超时60s
        this.restTemplate.setRequestFactory(factory);
    }

    @PostConstruct
    public void init() {
        log.info("小智AI咨询服务已启动, model={}, apiUrl={}", model, apiUrl);
    }

    @Override
    public AiConsultMessage chat(AiConsultMessage message, Long userId)
    {
        // 获取或创建用户对话历史
        List<AiConsultMessage> history = conversationCache
                .computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>());

        // 保存用户消息
        message.setRole("user");
        message.setCreateTime(java.time.LocalDateTime.now());
        history.add(message);

        // 控制历史长度
        while (history.size() > MAX_HISTORY_SIZE) {
            history.remove(0);
        }

        // 构建 LLM 请求
        String aiResponse = callLlmApi(history);

        // 保存AI回复
        AiConsultMessage reply = new AiConsultMessage("assistant", aiResponse);
        history.add(reply);

        return reply;
    }

    @Override
    public List<AiConsultMessage> getHistory(Long userId)
    {
        return conversationCache.getOrDefault(userId, Collections.emptyList());
    }

    @Override
    public void clearHistory(Long userId)
    {
        conversationCache.remove(userId);
    }

    /**
     * 调用 LLM API
     */
    private String callLlmApi(List<AiConsultMessage> history)
    {
        // 如果未配置 API Key，返回默认回复
        if (apiKey == null || apiKey.isEmpty() || "your-api-key".equals(apiKey)) {
            return generateLocalResponse(history);
        }

        try {
            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();

            // 系统消息
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            // 历史消息（取最近20轮）
            int startIdx = Math.max(0, history.size() - 20);
            for (int i = startIdx; i < history.size(); i++) {
                AiConsultMessage msg = history.get(i);
                Map<String, String> m = new HashMap<>();
                m.put("role", msg.getRole());
                m.put("content", msg.getContent());
                messages.add(m);
            }

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            // 发送请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity, Map.class);

            // 解析响应
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> msgObj = (Map<String, Object>) choice.get("message");
                    if (msgObj != null) {
                        return (String) msgObj.get("content");
                    }
                }
            }

            return "抱歉，我没有理解您的问题，请再试一次。";

        } catch (Exception e) {
            log.error("调用LLM API失败", e);
            return generateLocalResponse(history);
        }
    }

    /**
     * 本地兜底回复（未配置API Key或调用失败时使用）
     */
    private String generateLocalResponse(List<AiConsultMessage> history)
    {
        String lastMsg = "";
        for (int i = history.size() - 1; i >= 0; i--) {
            if ("user".equals(history.get(i).getRole())) {
                lastMsg = history.get(i).getContent().toLowerCase();
                break;
            }
        }

        // 简单的关键词匹配回复
        if (lastMsg.contains("你好") || lastMsg.contains("您好") || lastMsg.contains("hi")) {
            return "您好！我是小智，您的护理咨询助手。有什么可以帮助您的吗？";
        }
        if (lastMsg.contains("谢谢") || lastMsg.contains("感谢")) {
            return "不客气！如有其他护理方面的问题，随时可以问我。";
        }
        if (lastMsg.contains("护理等级") || lastMsg.contains("等级")) {
            return "护理等级是根据患者的病情严重程度和自理能力来划分的，通常分为特级护理、一级护理、二级护理和三级护理。不同等级对应不同的护理内容和频次。您可以在「护理等级」页面查看和管理相关信息。";
        }
        if (lastMsg.contains("护理项目") || lastMsg.contains("项目")) {
            return "护理项目包含各种具体的护理操作，如口腔护理、压疮护理、导尿护理等。每个项目都有对应的价格和要求。您可以在「护理项目」页面进行管理。";
        }
        if (lastMsg.contains("护理计划") || lastMsg.contains("计划")) {
            return "护理计划是根据患者的健康状况制定的个性化护理方案，包括护理目标、护理措施和评价标准。您可以在「护理计划」页面创建和管理。";
        }
        if (lastMsg.contains("压疮") || lastMsg.contains("褥疮")) {
            return "压疮（褥疮）的预防和护理要点：\n1. 定时翻身，每2小时一次\n2. 使用气垫床或减压垫\n3. 保持皮肤清洁干燥\n4. 加强营养支持\n5. 对高风险部位进行按摩和观察\n6. 发现红肿及时处理，避免发展到破溃阶段";
        }
        if (lastMsg.contains("跌倒") || lastMsg.contains("摔倒")) {
            return "预防患者跌倒的措施：\n1. 入院时进行跌倒风险评估\n2. 高危患者床头悬挂防跌倒标识\n3. 保持病房地面干燥、无障碍物\n4. 呼叫器放在患者触手可及处\n5. 指导患者使用床栏\n6. 定时巡视，关注高危患者";
        }
        if (lastMsg.contains("给药") || lastMsg.contains("用药")) {
            return "用药安全管理要点：\n1. 严格执行「三查七对」制度\n2. 注意药物的配伍禁忌\n3. 观察用药后不良反应\n4. 按时给药，避免遗漏\n5. 特殊药物（如抗生素）注意皮试\n6. 做好用药记录和交接班";
        }

        return "感谢您的咨询。作为护理AI助手，我可以帮您解答：\n\n• **护理等级**管理相关问题\n• **护理项目**的具体操作规范\n• **护理计划**的制定与执行\n• 压疮预防、跌倒防范等护理安全\n• 用药管理、感染控制等专业知识\n\n请告诉我您想了解哪方面的内容，我会尽力为您解答。\n\n💡 提示：如需接入真实AI大模型，请在 application.yml 中配置 `aiconsult.api.key`。";
    }
}
