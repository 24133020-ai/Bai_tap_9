package vn.iotstar.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.UserService;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final UserService userService;

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("profile", userService.findById(principal.getId()));
        return "home";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}
