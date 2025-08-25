package com.qyy.controller;

import com.qyy.aiservice.MyService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping(value = "/chat",produces = "text/html;charset=utf-8")
public class ChatController {

    @Autowired
    private MyService myService;

    @GetMapping
    public String chat(@RequestParam(value = "msg") String msg){
        return myService.chat(msg);
    }

//    @GetMapping(value = "/flux")
//    public Flux<String> fluxChat(@RequestParam(value = "msg") String msg){
//        return myService.fluxChat(msg);
//    }

    @GetMapping(value = "/flux/spe")
    public Flux<String> fluxChatSpe(@RequestParam("memoryId") String memoryId,@RequestParam(value = "msg") String msg){
        return myService.fluxChatSpe(memoryId,msg);
    }


//    @Autowired
//    private OpenAiChatModel model;
//
//
//    @GetMapping
//    public String chat(@RequestParam(value = "msg") String msg){
//        String chat = model.chat(msg);
//        return chat;
//    }

}
