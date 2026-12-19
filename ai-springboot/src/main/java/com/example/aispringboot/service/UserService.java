package com.example.aispringboot.service;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aispringboot.DTO.command.UserLoginCommandDTO;
import com.example.aispringboot.DTO.command.UserRegisterCommandDTO;
import com.example.aispringboot.DTO.response.UserLoginResponseDTO;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.enumClass.UserType;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.UserMapper;
import com.example.aispringboot.service.convert.UserConvert;
import com.example.aispringboot.util.JwtTokenUtil;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Resource
    private UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public UserLoginResponseDTO login(UserLoginCommandDTO commandDTO){
        //构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        //创建查询条件
        queryWrapper.eq(User::getUsername,commandDTO.getUsername())
                .or()
                .eq(User::getEmail,commandDTO.getUsername());
        //调用MP API查询(用变量接受查询结果)
        User user = userMapper.selectOne(queryWrapper);
        System.out.println(user);
        //判断用户是否存在
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        //判断用户密码是否正确
        String inputPassword = commandDTO.getPassword().trim();
        if(!passwordEncoder.matches(inputPassword,user.getPassword())){
            throw new BusinessException("密码错误");
        }
        //检查用户状态
        if(!user.isActive()){
            throw new BusinessException("用户已被禁用");
        }
        //生成Token
        String token = JwtTokenUtil.generateToken(user.getId(),user.getUsername(),user.getUserType());
        System.out.println(token);
        UserLoginResponseDTO loginResponseDTO = UserConvert.entityToLoginResponse(token,UserConvert.entityToDetailResponse(user),user);
        return loginResponseDTO;
    }

    //注册用户
    public UserLoginResponseDTO.UserDetailResponseDTO register(UserRegisterCommandDTO commandDTO){
        System.out.println(JSONUtil.parseObj(commandDTO));
        //验证密码是否一致
        if(!commandDTO.getPassword().equals(commandDTO.getConfirmPassword())){
            throw new BusinessException("两次输入密码不一致");
        }
        //验证用户名是否已存在
        LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(User::getUsername,commandDTO.getUsername());
        Long count1 = userMapper.selectCount(userQueryWrapper);
        if(count1 > 0){
            throw new BusinessException("用户名已存在");
        }

        //检查邮箱是否存在
        LambdaQueryWrapper<User> emailQueryWrapper = new LambdaQueryWrapper<>();
        emailQueryWrapper.eq(User::getEmail,commandDTO.getEmail());
        Long count2 = userMapper.selectCount(emailQueryWrapper);
        if(count2 > 0){
            throw new BusinessException("邮箱已存在");
        }

        //验证用户类型
        if(!UserType.isValidCode(commandDTO.getUserType())){
            throw new BusinessException("用户类型无效");
        }
        //创建用户
        //密码加密
        String encodedPassword = passwordEncoder.encode(commandDTO.getPassword().trim());
        User user = UserConvert.registerCommandToEntity(commandDTO,encodedPassword);
        userMapper.insert(user);
        return UserConvert.entityToDetailResponse(user);

    }
    //根据用户ID查询用户详情(供过滤器查询)
    public UserLoginResponseDTO.UserDetailResponseDTO getUserById(Long userId){
        User user = userMapper.selectById(userId);
        if(user == null){
            throw new BusinessException("用户不存在");
        }
        return UserConvert.entityToDetailResponse(user);
    }
}
