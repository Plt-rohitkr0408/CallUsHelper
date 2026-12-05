package com.homefix.HomeFix.SecurityConfig;

import com.homefix.HomeFix.model.User;
import com.homefix.HomeFix.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailService  implements  UserDetailsService {
    private final UserRepository userRepository;
    public CustomUserDetailService(UserRepository repository){
        this.userRepository =  repository;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if(!userRepository.existsByEmail(username)){
           throw new UsernameNotFoundException("USER not found Exception") ;
        }

        User user = userRepository.findByEmail(username);
        return new CustomUserDetail(user);
    }
}
