package com.n11bootcamp.jwtrefreshtokenodev.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/all")
    public String allAccess() {
        return "Public İçerik: Sisteme başarılı bir şekilde giriş yaptınız (JWT geçerli).";
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public String userAccess() {
        return "User İçeriği: Sadece yetkili kullanıcılar veya adminler görebilir.";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminAccess() {
        return "Admin İçeriği: Sadece Sistem Yöneticileri bu gizli veriye ulaşabilir.";
    }
}