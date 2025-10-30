package com.senac.Vitor.service;

import com.senac.Vitor.config.SecurityConfiguration;
import com.senac.Vitor.dto.LoginUserDto;
import com.senac.Vitor.dto.RecoveryJwtTokenDto;
import com.senac.Vitor.dto.request.UsuarioRequest;
import com.senac.Vitor.dto.response.UsuarioResponse;
import com.senac.Vitor.entity.Role;
import com.senac.Vitor.entity.RoleName;
import com.senac.Vitor.entity.Usuario;
import com.senac.Vitor.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RoleService roleService;
    private final SecurityConfiguration securityConfiguration;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;

    public UsuarioService(UsuarioRepository usuarioRepository,RoleService roleService, SecurityConfiguration securityConfiguration,
                          JwtTokenService jwtTokenService,AuthenticationManager authenticationManager){
        this.usuarioRepository = usuarioRepository;
        this.roleService = roleService;
        this.securityConfiguration = securityConfiguration;
        this.jwtTokenService = jwtTokenService;
        this.authenticationManager = authenticationManager;

    }

    //Método para Listar Usuário
    public List<Usuario> listarTodosOsUsuarios(){
        return usuarioRepository.findAll();
    }

    //Método para listar determinado usuário
    public Usuario listarUsuarioPodId(Integer id){
        return usuarioRepository.findById(id).orElse(null);
    }

    //Método para criar usuário
    public UsuarioResponse criarUsuario(UsuarioRequest usuarioRequest){
        Usuario usuarioSalvo = new Usuario();

        usuarioSalvo.setLogin(usuarioRequest.getLogin());
        usuarioSalvo.setSenha(usuarioRequest.getSenha());
        usuarioSalvo.setStatus(usuarioRequest.getStatus());

        Role role;
        RoleName roleName = usuarioRequest.getRole();
        role = roleService.getRolesByName(roleName);
        usuarioSalvo.setRoles(List.of(role));

        Usuario usuarioTemp = usuarioRepository.save(usuarioSalvo);
        UsuarioResponse usuarioResponse = new UsuarioResponse();

        usuarioResponse.setLogin(usuarioTemp.getLogin());
        usuarioResponse.setSenha(usuarioTemp.getSenha());
        usuarioResponse.setStatus(usuarioTemp.getStatus());
        usuarioResponse.setRole(usuarioTemp.getRoles().getFirst());


        return usuarioResponse;

    }

    public RecoveryJwtTokenDto autenticarUsuario(LoginUserDto loginUserDto) {

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                new UsernamePasswordAuthenticationToken(loginUserDto.login(), loginUserDto.senha());

        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        return new RecoveryJwtTokenDto(jwtTokenService.generateToken(userDetails));
    }
}
