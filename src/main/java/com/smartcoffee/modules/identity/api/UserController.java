package com.smartcoffee.modules.identity.api;
import com.smartcoffee.common.api.ApiResponse; 
import com.smartcoffee.common.context.CorrelationContext; 
import com.smartcoffee.common.security.CurrentActorProvider; 
import com.smartcoffee.modules.identity.application.UserQueryService; 
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/users") 
public class UserController { 
    private final UserQueryService users; 
    private final CurrentActorProvider actor; 
    public UserController(UserQueryService u,CurrentActorProvider a){
        users=u;actor=a;
    } 
    @GetMapping("/me") ApiResponse<UserResponse> me(){
        return ApiResponse.ok(users.me(actor.require().userId()),
        CorrelationContext.requestId());
    } 
}
