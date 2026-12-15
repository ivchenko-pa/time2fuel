package org.example.backend.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.backend.dto.MongoUserDto;
import org.example.backend.model.MongoUser;
import org.example.backend.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    final UserService userService;

    @GetMapping(produces = "text/plain")
    public String getUser(){
        return SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
    }

    @PostMapping(value ="/login", produces = "text/plain")
    public String login(){
                return SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();
    }

    @PostMapping("/createNew")
    public void createNewUser(@RequestBody MongoUserDto mongoUserDto){
        userService.createNewUser(mongoUserDto);
    }

    @GetMapping("/logout")
    public void logout(HttpSession session){
        //Session beenden!
        session.invalidate();
        //SecurityContext löschen
        SecurityContextHolder.clearContext();
    }

    @GetMapping("/profile")
    public MongoUserDto getProfile(@AuthenticationPrincipal MongoUser mongoUser){
        return userService.getProfile(mongoUser.email());
    }

    @PostMapping("/profile")
    public void updateProfile(@AuthenticationPrincipal MongoUser mongoUser, @RequestBody MongoUserDto mongoUserDto){
        userService.updateProfile(mongoUser.email(), mongoUserDto);
    }
}
