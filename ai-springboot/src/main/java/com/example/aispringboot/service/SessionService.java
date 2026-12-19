package com.example.aispringboot.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.example.aispringboot.AiService.StructOutPut;
import com.example.aispringboot.DTO.command.SessionStartDTO;
import com.example.aispringboot.entity.Session;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.SessionMapper;
import com.example.aispringboot.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SessionService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SessionMapper sessionMapper;

    //插入数据库（返回的是会话实体）
    public Session createSession(Long userId, SessionStartDTO sessionStartDTO) {
        //验证用户是否存在
        User user = userMapper.selectById(userId);
        if(user != null){
            //创建会话记录
            Session session = Session.builder()
                    .userId(userId)
                    .sessionTitle(sessionStartDTO.getSessionTitle())
                    .startedAt(LocalDateTime.now())
                    .build();
            //如果未提供标题
            if(StrUtil.isBlank(sessionStartDTO.getSessionTitle())){
                session.setSessionTitle("宁渡AI助手 - "+ DateUtil.format(LocalDateTime.now(),"MM-dd HH:mm"));
            }
            //插入记录
            sessionMapper.insert(session);
            return session;
        }
        return null;
    }
}
