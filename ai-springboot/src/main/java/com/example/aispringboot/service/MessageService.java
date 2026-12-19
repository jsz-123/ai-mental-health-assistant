package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aispringboot.DTO.response.MessageResponseDTO;
import com.example.aispringboot.entity.Message;
import com.example.aispringboot.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MessageService {
    @Autowired
    private MessageMapper messageMapper;
    public Message saveUserMessage(Long sessionId,String content,String emotion_tag){
        //构建用户消息实体
        Message userMessage = Message.builder()
                .sessionId(sessionId)
                .senderType(1)
                .messageType(1)
                .content(content)
                .emotionTag(emotion_tag)
                .createdAt(LocalDateTime.now())
                .build();
        //将用户消息插入message表中
        messageMapper.insert(userMessage);
        return userMessage;
    }
    //保存Ai的消息
    public Message saveAiMessage(Long sessionId,String content,String aiModel) {
        //构建Ai消息实体
        Message aiMessage = Message.builder()
                .sessionId(sessionId)
                .senderType(2)
                .messageType(1)
                .content(content)
                .aiModel(aiModel)
                .createdAt(LocalDateTime.now())
                .build();
        //将Ai消息插入message表中
        messageMapper.insert(aiMessage);
        return aiMessage;
    }
    //根据会话ID查询最新消息
    public Integer getMessageCountBySessionId(Long sessionId){
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getSessionId,sessionId);
        Long count = messageMapper.selectCount(queryWrapper);
        if(count == null){
            return 0;
        }
        return count.intValue();
    }
    //获取会话的最后一条消息
    public MessageResponseDTO getLastMessageBySessionId(Long sessionId){
        LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getSessionId,sessionId)//得到所有的会话，生成列表
                .orderByDesc(Message::getCreatedAt)//按创建时间降序排序，最新的消息在最前面
                .last("limit 1");//获取最新的那条消息
        Message lastMessage = messageMapper.selectOne(queryWrapper);//获取实体，这个还需要转成response
        return lastMessage != null ? convertToResponse(lastMessage) : null;

    }

    //将message实体转换为messageResponseDTO实体
    public MessageResponseDTO convertToResponse(Message message){
        if(message == null){
            return null;
        }

        //手动赋值字段

        MessageResponseDTO responseDTO = new MessageResponseDTO();
        responseDTO.setId(message.getId());
        responseDTO.setSessionId(message.getSessionId());
        responseDTO.setSendType(message.getSenderType());
        responseDTO.setSendTypeDesc(message.getSenderTypeDesc());
        responseDTO.setMessageType(message.getMessageType());
        responseDTO.setContent(message.getContent());
        responseDTO.setEmotionTag(message.getEmotionTag());
        responseDTO.setAiModel(message.getAiModel());
        responseDTO.setCreatedAt(message.getCreatedAt());

        //设置描述字段（通过实体方法获得）
        responseDTO.setSenderTypeDesc(message.getSenderTypeDesc());
        responseDTO.setMessageTypeDesc(message.getMessageTypeDesc());

        //计算消息长度
        responseDTO.calculateContentLength();
        return responseDTO;
    }
}
