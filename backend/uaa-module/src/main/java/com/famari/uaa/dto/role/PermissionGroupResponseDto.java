package com.famari.uaa.dto.role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Permissions of one module, e.g. module "fleet" with fleet.view, fleet.create ...
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PermissionGroupResponseDto {

    private String module;
    private List<PermissionResponseDto> permissions;
}
