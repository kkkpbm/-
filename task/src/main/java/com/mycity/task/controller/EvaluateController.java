package com.mycity.task.controller;

import com.mycity.task.entity.Evaluate;
import com.mycity.task.entity.Result;
import com.mycity.task.service.EvaluateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/evaluate")
public class EvaluateController {

    @Autowired
    private EvaluateService evaluateService;
    // 提交评价
    @PostMapping("/add")
    public Result addEvaluate(@RequestBody Evaluate evaluate) {
        evaluateService.addEvaluate(
                evaluate.getTaskId(),
                evaluate.getFromUserId(),
                evaluate.getToUserId(),
                evaluate.getScore(),
                evaluate.getContent()
        );
        return Result.success("评价提交成功");
    }

    //获取评价列表
    @GetMapping("/list")
    public Result list(@RequestParam Long taskId) {
        return Result.success(evaluateService.listByTaskId(taskId));
    }




}
