package com.aniprognosis.assistant;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/assistant")
public class AssistantController {
    private final AssistantService service;public AssistantController(AssistantService service){this.service=service;}
    @PostMapping("/ask") public AssistantService.Answer ask(Authentication auth,@Valid @RequestBody AssistantService.Question q){return service.ask(auth.getName(),q);}
}
