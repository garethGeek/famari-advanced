package com.famari.uaa.serviceimpl.role;

import com.famari.common.exception.ResourceNotFoundException;
import com.famari.uaa.dto.role.PermissionGroupResponseDto;
import com.famari.uaa.dto.role.PermissionResponseDto;
import com.famari.uaa.dto.role.RoleResponseDto;
import com.famari.uaa.entity.role.Role;
import com.famari.uaa.mapper.role.RoleMapper;
import com.famari.uaa.repository.role.PermissionRepository;
import com.famari.uaa.repository.role.RoleRepository;
import com.famari.uaa.repository.user.UserRepository;
import com.famari.uaa.service.role.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final RoleMapper roleMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponseDto> listRoles() {
        return roleRepository.findAllByOrderByLevelDesc().stream()
                .map(r -> roleMapper.toDto(r, userRepository.countByRoleId(r.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponseDto getRole(Long id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role", id));
        return roleMapper.toDto(role, userRepository.countByRoleId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionGroupResponseDto> listPermissionsByModule() {
        Map<String, List<PermissionResponseDto>> grouped = permissionRepository.findAllByOrderByModuleAscIdAsc().stream()
                .map(roleMapper::toDto)
                .collect(Collectors.groupingBy(PermissionResponseDto::getModule, LinkedHashMap::new, Collectors.toList()));
        return grouped.entrySet().stream()
                .map(e -> new PermissionGroupResponseDto(e.getKey(), e.getValue()))
                .toList();
    }
}
