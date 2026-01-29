package com.security.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.security.demo.dto.AuthRequest;
import com.security.demo.dto.JwtResponse;
import com.security.demo.dto.Product;
import com.security.demo.dto.RefreshTokenRequest;
import com.security.demo.entity.RefreshToken;
import com.security.demo.entity.UserInfo;
import com.security.demo.repository.RefreshTokenRepository;
import com.security.demo.service.JwtService;
import com.security.demo.service.ProductService;
import com.security.demo.service.RefreshTokenService;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService service;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private RefreshTokenService refreshTokenService;
    
    @Autowired
    private JwtResponse jwtResponse;

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome this endpoint is not secure";
    }

    @PostMapping("/new")
    public String addNewUser(@RequestBody UserInfo userInfo){
        return service.addUser(userInfo);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<Product> getAllTheProducts() {
        return service.getProducts();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public Product getProductById(@PathVariable int id) {
        return service.getProduct(id);
    }
    
    @PostMapping("/login")
    public JwtResponse authenticateAndGetToken(@RequestBody AuthRequest authRequest) {
    	Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequest.getUsername(),authRequest.getPassword()));
    	if(authentication.isAuthenticated())
    	{
    		RefreshToken refToken = refreshTokenService.createRefreshToken(authRequest.getUsername());
    		String accessToken=jwtService.generateToken(authRequest.getUsername());
    		JwtResponse jwtResponse2 = jwtResponse.builder().accessToken(accessToken).refreshToken(refToken.getToken()).build();
    		return jwtResponse2;
    	}
    	else
    	{
            throw new UsernameNotFoundException("invalid user request !");
        }
    }
    
    @PostMapping("/refreshToken")
    public JwtResponse refreshToken(@RequestBody RefreshTokenRequest refreshTokenRequest) {
    	Optional<RefreshToken> token = refreshTokenService.findByToken(refreshTokenRequest.getRefreshToken());
    	Optional<RefreshToken> rToken = token.map(refreshTokenService::verifyExpiration);
    	Optional<UserInfo> userMap = rToken.map(RefreshToken::getUserInfo);
    	
    	Optional<JwtResponse> response= userMap.map(userInfo->{
    		String accessToken = jwtService.generateToken(userInfo.getName());
    		
    		return JwtResponse.builder().accessToken(accessToken).refreshToken(refreshTokenRequest.getRefreshToken()).build();
    	});
    	
    	return response.orElseThrow(()->new RuntimeException(
                "Refresh token is not in database!"));
    }


}

