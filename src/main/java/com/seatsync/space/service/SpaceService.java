package com.seatsync.space.service;

import com.seatsync.common.error.NotFoundException;
import com.seatsync.space.domain.Space;
import com.seatsync.space.dto.SpaceCreateRequest;
import com.seatsync.space.dto.SpaceResponse;
import com.seatsync.space.repository.SpaceRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpaceService {

    private final SpaceRepository spaceRepository;

    public SpaceService(SpaceRepository spaceRepository) {
        this.spaceRepository = spaceRepository;
    }

    @Transactional
    public SpaceResponse create(SpaceCreateRequest request) {
        Space space = spaceRepository.save(new Space(request.name(), request.location(), request.capacity()));
        return SpaceResponse.from(space);
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> findAll() {
        return spaceRepository.findAll().stream()
                .map(SpaceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SpaceResponse findById(Long id) {
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("공간을 찾을 수 없습니다."));
        return SpaceResponse.from(space);
    }
}
