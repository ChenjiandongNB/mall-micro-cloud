package com.example.mall.aisearch.feign;

import com.example.mall.common.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        contextId = "ai-python-feign",
        name = "python-ai-server",
        url = "${ai.python.base-url}"
)
public interface AiPythonFeignClient {

    @GetMapping("/api/v1/recommend")
    Result<Object> recommend(@RequestParam("query") String query,
                             @RequestParam("thread_id") String threadId);

    @GetMapping("/api/v1/extract")
    Result<Object> extract(@RequestParam("query") String query);
}
