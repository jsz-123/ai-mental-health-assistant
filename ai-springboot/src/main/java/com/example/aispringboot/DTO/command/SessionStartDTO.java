package com.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SessionStartDTO {
    @Size(min = 1, max = 200, message = "会话标题长度必须在1到200之间字符")
    private String sessionTitle;
    @Size(min = 1, max = 2000, message = "初始消息长度必须在1到200之间字符")
    @NotBlank(message = "初始消息不能为空")
    private String initialMessage;
}
