package com.seatsync.space.controller;

import com.seatsync.space.dto.SpaceCreateRequest;
import com.seatsync.space.dto.SpaceResponse;
import com.seatsync.space.service.SpaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/spaces")
@Tag(name = "Spaces", description = "예약 가능한 공간 API")
public class SpaceController {

    private final SpaceService spaceService;

    public SpaceController(SpaceService spaceService) {
        this.spaceService = spaceService;
    }

    @Operation(summary = "공간 등록", description = "예약 가능한 공간의 이름, 위치, 수용 인원을 등록합니다.")
    @PostMapping
    public ResponseEntity<SpaceResponse> create(@Valid @RequestBody SpaceCreateRequest request) {
        SpaceResponse response = spaceService.create(request);
        return ResponseEntity.created(URI.create("/api/spaces/" + response.id())).body(response);
    }

    @Operation(summary = "공간 목록 조회", description = "등록된 모든 공간을 조회합니다.")
    @GetMapping
    public List<SpaceResponse> findAll() {
        return spaceService.findAll();
    }

    @Operation(summary = "공간 상세 조회", description = "공간 ID로 단일 공간의 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public SpaceResponse findById(@Parameter(description = "조회할 공간 ID", example = "1") @PathVariable Long id) {
        return spaceService.findById(id);
    }
}
