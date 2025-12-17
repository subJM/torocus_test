package com.brsx.torocus.app.web.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/invite")
public class InviteController {

    @GetMapping({"", "/", "/index.html"})
    public ResponseEntity<Resource> index() {
        Resource resource = new ClassPathResource("static/invite/index.html");
        if (resource.exists()) {
            return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(resource);
        }
        return ResponseEntity.notFound().build();
    }
}


