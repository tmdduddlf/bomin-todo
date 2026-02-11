package com.bomin.todo.uwsim.controller;

import com.bomin.todo.uwsim.dto.UwSimulationDto.ProcessRequestDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.ProcessResultDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunAllRequestDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunAllResponseDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.RunCaseResponseDto;
import com.bomin.todo.uwsim.dto.UwSimulationDto.TestCaseRequestDto;
import com.bomin.todo.uwsim.service.UwSimulationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/uw-sim")
public class UwSimulationController {
    private final UwSimulationService service;

    public UwSimulationController(UwSimulationService service) {
        this.service = service;
    }

    /** 화면에서 보낸 케이스 1건을 실행한다. */
    @PostMapping("/run-case")
    public ResponseEntity<RunCaseResponseDto> runCase(@RequestBody(required = false) TestCaseRequestDto request) {
        if (request == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.runCase(request));
    }

    /** 화면에서 보낸 케이스 묶음을 실행한다. */
    @PostMapping("/run-all")
    public RunAllResponseDto runAll(@RequestBody(required = false) RunAllRequestDto request) {
        return service.runAll(request);
    }

    /** 타상품 전환 공통 프로세스를 실행한다. */
    @PostMapping("/run-transfer")
    public ProcessResultDto runTransfer(@RequestBody(required = false) ProcessRequestDto request) {
        return service.runProcess(request, "TRANSFER_SCENARIO_001", "타상품 전환");
    }

    /** 부담보 공통 프로세스를 실행한다. */
    @PostMapping("/run-burden")
    public ProcessResultDto runBurden(@RequestBody(required = false) ProcessRequestDto request) {
        return service.runProcess(request, "BURDEN_SCENARIO_001", "부담보");
    }
}
