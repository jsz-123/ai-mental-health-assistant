package com.example.aispringboot.controller;

import cn.hutool.json.JSONUtil;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.aispringboot.AiService.PsychologicalService;
import com.example.aispringboot.AiService.StructOutPut;
import com.example.aispringboot.DTO.command.SessionStartDTO;
import com.example.aispringboot.DTO.command.StreamDTO;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.common.ResultCode;
import com.example.aispringboot.util.JwtTokenUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/psychological-chat")
public class Psychologicalchat {
    @Autowired
    private PsychologicalService psychologicalService;
    @PostMapping("/session/start")
    public Result<StructOutPut.StreamChatSession> startSession(@Valid @RequestBody SessionStartDTO sessionStartDTO){
        //获取当前用户（因为会话表要和用户ID进行关联，会话属于用户）
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);//创建JWT对象
        Long userId = jwt.getClaim("userId").asLong();
        //调用service进行会话插入逻辑
        StructOutPut.StreamChatSession sessionInfo = psychologicalService.startSession(userId,sessionStartDTO);
        return Result.ok(sessionInfo);
    }
    @PostMapping(value = "/stream",produces = "text/event-stream")
    public Flux<ServerSentEvent<String>> StreamChat(@Valid @RequestBody StreamDTO streamDTO){
        //获取当前用户id
        String token = JwtTokenUtil.getCurrentToken();
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        Long userId = jwt.getClaim("userId").asLong();
        if(userId == null){
            return Flux.just(ServerSentEvent.<String>builder()
                    .event("error")
                    .data(JSONUtil.toJsonStr(Result.error(ResultCode.UNAUTHORIZED.getCode(),ResultCode.UNAUTHORIZED.getMsg(),"用户未登录")))
                    .build());
        }
        //开始流式对话

        return psychologicalService.streamChat(streamDTO.getSessionId(),streamDTO.getUserMessage())
                .map(Fragment -> {
                    return ServerSentEvent.<String>builder()
                            .event("message")
                            .data(JSONUtil.toJsonStr(Result.ok(Map.of("content",Fragment,"type","normal"))))
                            .build();
                })
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .event("done")
                        .data("{}")
                        .build()
                ))
                .delayElements(Duration.ofMillis(50));//添加一个延时，确保流式输出的体验更自然
    }

}
