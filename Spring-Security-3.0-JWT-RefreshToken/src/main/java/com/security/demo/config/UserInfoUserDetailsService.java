package com.security.demo.config;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.security.demo.entity.UserInfo;
import com.security.demo.repository.UserInfoRepository;

@Service
public class UserInfoUserDetailsService implements UserDetailsService {
	
	private UserInfoRepository repository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<UserInfo> userInfo = repository.findByName(username);
		userInfo.map(UserInfoUserDetails::new).orElseThrow(()->new UsernameNotFoundException("user not found " + username));
		return null;
	}

}
