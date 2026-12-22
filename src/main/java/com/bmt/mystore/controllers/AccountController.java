
package com.bmt.mystore.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.bmt.mystore.models.AppUser;
import com.bmt.mystore.models.RegisterModel;
import com.bmt.mystore.services.AppUserService;

import jakarta.validation.Valid;

@Controller
public class AccountController {

    private final AppUserService appUserService;

    public AccountController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/register")
    public String register(Model model) {

        model.addAttribute("registerModel", new RegisterModel());

        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerModel") RegisterModel registerModel,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        if (appUserService.findByEmail(registerModel.getEmail()) != null) {
            model.addAttribute("emailError", "Email already registered!");
            return "register";
        }

        AppUser user = new AppUser();

        user.setFirstName(registerModel.getFirstName());
        user.setLastName(registerModel.getLastName());
        user.setEmail(registerModel.getEmail());
        user.setPassword(registerModel.getPassword());

        appUserService.registerUser(user);

        return "redirect:/login";
    }
}
