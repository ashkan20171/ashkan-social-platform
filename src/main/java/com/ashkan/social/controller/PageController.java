package com.ashkan.social.controller;
import org.springframework.stereotype.Controller; import org.springframework.web.bind.annotation.GetMapping;
@Controller public class PageController { @GetMapping({"/","/app","/login","/register"}) public String index(){return "index.html";} }
