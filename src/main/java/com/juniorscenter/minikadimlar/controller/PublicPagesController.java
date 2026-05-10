package com.juniorscenter.minikadimlar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicPagesController {

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }

    @GetMapping("/gizlilik-politikasi")
    public String privacyPolicy() {
        return "forward:/gizlilik-politikasi.html";
    }

    @GetMapping("/kullanim-kosullari")
    public String termsOfUse() {
        return "forward:/kullanim-kosullari.html";
    }

    @GetMapping("/hesap-silme")
    public String accountDeletion() {
        return "forward:/hesap-silme.html";
    }
}
