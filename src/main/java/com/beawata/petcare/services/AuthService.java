package com.beawata.petcare.services;

import com.beawata.petcare.dto.UserDTO;
import com.beawata.petcare.entities.User;
import com.beawata.petcare.repositories.UserRepository;
import com.beawata.petcare.services.exceptions.ForbiddenException;
import com.beawata.petcare.util.CustomUserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomUserUtil userUtil;

    protected User authenticated() {
        String username;
        try {
            username = userUtil.getLoggedUsername();
        } catch (Exception e) {
            throw new UsernameNotFoundException("Invalid user");
        }

        User user = userRepository.findByEmail(username);
        if (user == null) {
            throw new UsernameNotFoundException("Invalid user");
        }
        return user;
    }

//    protected User authenticated() {
//        try {
//            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//            Jwt jwtPrincipal = (Jwt) authentication.getPrincipal();
//            String username = jwtPrincipal.getClaim("username");
//            return userRepository.findByEmail(username);
//        }
//        catch (Exception e) {
//            throw new UsernameNotFoundException("Invalid user");
//        }
//    }


    public void validateSelfOrAdmin(Long userId) {
        User me = authenticated();

        if(me.hasRole("ROLE_ADMIN")) {
            return;
        }
        if(!me.getId().equals(userId)) {
            throw new ForbiddenException("Acesso negado.");
        }
    }
}
