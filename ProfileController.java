package com.shopeasy.controller;

import com.shopeasy.model.User;
import com.shopeasy.model.Order;
import com.shopeasy.service.CartService;
import com.shopeasy.service.OrderService;
import com.shopeasy.service.UserService;
import com.shopeasy.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final OrderService orderService;
    private final CartService cartService;
    private final UserRepository userRepository;

    @GetMapping
    public String profilePage(Model model, Principal principal, HttpSession session) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User user = userService.getUserByEmail(principal.getName());
        List<Order> orders = orderService.getOrdersByEmail(user.getEmail());

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);
        model.addAttribute("cartCount", cartService.getCartCount(session));

        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@ModelAttribute("user") User updatedUser, 
                                Principal principal, 
                                RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        User existingUser = userService.getUserByEmail(principal.getName());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());
        existingUser.setCity(updatedUser.getCity());
        existingUser.setPincode(updatedUser.getPincode());
        
        userRepository.save(existingUser);
        
        redirectAttributes.addFlashAttribute("toast", "Profile updated successfully!");
        return "redirect:/profile";
    }
}
