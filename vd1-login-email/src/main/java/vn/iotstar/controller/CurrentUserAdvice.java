package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.service.UserService;

/** Đưa thông tin user đang đăng nhập (UserDTO) ra header.html của mọi trang. */
@ControllerAdvice
@RequiredArgsConstructor
public class CurrentUserAdvice {

    private final UserService userService;

    @ModelAttribute("currentUser")
    public UserDTO currentUser(Authentication authentication) {
        return authentication == null ? null : userService.findByEmail(authentication.getName());
    }
}
