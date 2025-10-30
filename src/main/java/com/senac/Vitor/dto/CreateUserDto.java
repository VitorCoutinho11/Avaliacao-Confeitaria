package com.senac.Vitor.dto;

import com.senac.Vitor.entity.RoleName;

public record CreateUserDto(
        String login,
        String senha,
        RoleName role) {
}
