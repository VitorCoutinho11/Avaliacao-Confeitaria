package com.senac.Vitor.dto;

import com.senac.Vitor.entity.Role;

import java.util.List;

public record RecoveryUserDto(Long id,
                              String login,
                              List<Role> roles) {
}
