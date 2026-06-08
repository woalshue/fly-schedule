package com.nhnacademy.springaiflyschedulepractice.controller;

import com.nhnacademy.springaiflyschedulepractice.service.FunctionCallTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test")
public class FunctionCallTestController {

    private final FunctionCallTestService functionCallTestService;

    // GET /api/test/function-calling?message=10과20의합은?
    @GetMapping("/function-calling")
    public String testFunctionCalling(@RequestParam String message) {

        return this.functionCallTestService.testFunctionCalling(message);
    }
}