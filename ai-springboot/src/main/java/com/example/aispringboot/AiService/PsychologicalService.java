package com.example.aispringboot.AiService;

import com.example.aispringboot.DTO.command.SessionStartDTO;
import com.example.aispringboot.DTO.response.MessageResponseDTO;
import com.example.aispringboot.entity.Session;
import com.example.aispringboot.service.MessageService;
import com.example.aispringboot.service.SessionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.BaseChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
@SuppressWarnings({"removal", "deprecation"})
public class PsychologicalService {

    @Autowired
    @Qualifier("open-ai")
    //创建聊天室
    private ChatClient chatClient;

    @Autowired
    private ChatMemory chatMemory;

    @Autowired
    private SessionService sessionService;//引入专门插入数据的Service
    @Autowired
    private MessageService messageService;

    public StructOutPut.StreamChatSession startSession(Long userId, SessionStartDTO sessionStartDTO) {
        //创建数据库的会话记录
        Session session = sessionService.createSession(userId, sessionStartDTO);
        //将用户的初始消息插入message表中
        messageService.saveUserMessage(session.getId(),sessionStartDTO.getInitialMessage(),null);
        //创建会话信息
        String sessionId = "session_"+session.getId();
        StructOutPut.StreamChatSession sessionInfo = new StructOutPut.StreamChatSession(
                sessionId,
                userId,
                sessionStartDTO.getInitialMessage(),
                System.currentTimeMillis(),
                System.currentTimeMillis()+86400000L,//24小时
                1,
                "ACTIVE"
        );
        return sessionInfo;
    }


    public Flux<String> streamChat(String sessionId,String userMessage) {
        //创建响应流
        return Flux.create(sink -> {
            //sink.next("数据1");//发布数据
            //sink.complete();//发布完成信号
            //sink.error(exception);//发布错误信号
            Long dbSessionId = getSessionId(sessionId);
            if(dbSessionId == null){
                sink.error(new RuntimeException("会话ID格式错误"));
                    return;
            }
            //是否为初始消息
            boolean isInitialMessage = false;
            //检查是否为初始消息.避免重复保存(查看message表里面对应的sessionId的消息数量)
            Integer messageCount = messageService.getMessageCountBySessionId(dbSessionId);
            if(messageCount == 1){
                MessageResponseDTO lastMessage =  messageService.getLastMessageBySessionId(dbSessionId);
                if(lastMessage != null && lastMessage.getSendType() == 1 && userMessage.equals(lastMessage.getContent())){//保证用户消息已经发送过
                    isInitialMessage = true;
                }
            }
            if(!isInitialMessage){
                //保存用户消息到message表中
                messageService.saveUserMessage(dbSessionId,userMessage,null);
            }

            //进行流式对话
            //生成对话记忆管理
            String conversationId = "conversation_"+sessionId;
            //构建系统提示词
            List<Message> userMessages = new ArrayList<>();
            userMessages.add(new UserMessage(userMessage));
            chatMemory.add(conversationId,userMessages);
            Prompt prompt = new Prompt(List.of(
                    new SystemMessage(PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT)
            ));
            //存储ai完整的相应，片段拼接
            StringBuilder fullResponse = new StringBuilder();

            //使用chatClient进行流式对话，发送消息到OpenAI
            chatClient
                    .prompt(prompt)
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,conversationId))
                    .stream()
                    .content()
                    .doOnNext(Fragment->{
                        fullResponse.append(Fragment);
                        sink.next(Fragment);
                    })
                    .doOnComplete(() -> {
                        //将Ai的回复插入message表中
                        messageService.saveAiMessage(dbSessionId,fullResponse.toString(),"openai");
                        //添加ai回复到chatMemory
                        List<Message> aiMessages = new ArrayList<>();
                        aiMessages.add(new AssistantMessage(fullResponse.toString()));
                        chatMemory.add(conversationId,aiMessages);
                        sink.complete();//发布完成信号
                    })
                    .doOnError(error -> {
                        sink.error(error);
                    })
                    .subscribe();//订阅并启动流
        });
    }

    //获取参数中的sessionId,扣除前缀“session_”
    public Long getSessionId(String sessionId){
        if(sessionId != null && sessionId.startsWith("session_")){
            String sessionIdStr = sessionId.substring("session_".length());
            return Long.valueOf(sessionIdStr);
        }
        return null;
    }
}
