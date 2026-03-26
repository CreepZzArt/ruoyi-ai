package com.ruoyi.ai.controller;

import com.ruoyi.ai.domain.AiAssistant;
import com.ruoyi.ai.domain.dto.AiChatRequest;
import com.ruoyi.ai.domain.dto.AiResponse;
import com.ruoyi.ai.service.AiChatService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.common.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI对话Controller
 */
@RestController
@RequestMapping("/ai/chat")
public class AiChatController extends BaseController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 发送对话
     */
    @PreAuthorize("@ss.hasPermi('ai:chat:send')")
    @PostMapping("/send")
    public AjaxResult send(@Valid @RequestBody AiChatRequest request) {
        HttpServletRequest httpRequest = ServletUtils.getRequest();

        // 设置用户信息
        if (getUserId() != null) {
            request.setUserId(getUserId());
            request.setUserName(getUsername());
        }

        // 设置IP
        request.setIpaddr(IpUtils.getIpAddr(httpRequest));

        // ========== 添加助手启用状态校验 ==========
        // 先查询助手配置
        AiAssistant assistant = aiChatService.getAssistantConfig(request.getAssistantCode());
        if (assistant == null) {
            return error("助手不存在");
        }
        if (!"0".equals(assistant.getEnabled())) {
            return error("助手已禁用，无法使用");
        }
        // ========================================

        AiResponse response = aiChatService.sendChat(request);
        return success(response);
    }

    /**
     * 流式对话（SSE模式）
     */
    @PreAuthorize("@ss.hasPermi('ai:chat:send')")
    @PostMapping(value = "/stream")
    public SseEmitter stream(@Valid @RequestBody AiChatRequest request) {
        HttpServletRequest httpRequest = ServletUtils.getRequest();

        // 设置用户信息
        if (getUserId() != null) {
            request.setUserId(getUserId());
            request.setUserName(getUsername());
        }

        request.setIpaddr(IpUtils.getIpAddr(httpRequest));
        request.setStream(true);

        // 创建SSE发射器，超时时间设置为5分钟
        SseEmitter emitter = new SseEmitter(300000L);

        // 异步处理流式对话
        aiChatService.sendChatStream(request, emitter);

        return emitter;
    }

    /**
     * 获取会话历史
     */
    @PreAuthorize("@ss.hasPermi('ai:chat:query')")
    @GetMapping("/history/{sessionId}")
    public AjaxResult history(@PathVariable String sessionId) {
        // TODO: 实现获取会话历史
        return success("会话历史查询功能开发中");
    }
}