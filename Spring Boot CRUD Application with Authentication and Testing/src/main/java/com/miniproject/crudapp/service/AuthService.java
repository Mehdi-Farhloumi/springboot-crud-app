package com.miniproject.crudapp.service;

import com.miniproject.crudapp.dto.LoginRequest;
import com.miniproject.crudapp.dto.RegisterRequest;
import com.miniproject.crudapp.models.User;
import com.miniproject.crudapp.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AuthService {
    private UserRepository userRepository;


    @Autowired
    public AuthService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    public ResponseEntity<String> registerUser(RegisterRequest registerRequest){
        if(userRepository.existsByEmail(registerRequest.getEmail())){
            String userAlreadyExist = "User already exists.";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(userAlreadyExist);
        }
        User user = new User(registerRequest.getIdentifier(),
                                registerRequest.getEmail(),
                                registerRequest.getPassword());
        String success = "User successfully registered";
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(success);

    }

    public ResponseEntity<String> userLogin(LoginRequest loginRequest){
        User user = userRepository.findByIdentifier(loginRequest.getIdentifier());
        if(user==null || !user.getPassword().equals(loginRequest.getPassword())){
            String invalidCreds = "Invalid Credentials";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(invalidCreds);
        }
        String loginSuccess = "Login successful." + "\nUser id : "+user.getId();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(loginSuccess);
    }

    public ResponseEntity<String> deleteUser(int id){
        var user = userRepository.findById(id);
        if(user.isEmpty()){
            String userNotFound="User doesn't exist with this id ";
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(userNotFound);
        }
        userRepository.delete(user.get());
        String userDeleted = "User deleted successfully";
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(userDeleted);
    }

    public ResponseEntity<User> findUserById(int id) {
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public List<User> findAllUsers(){
        List<User> users = userRepository.findAll();
        return users;
    }
}
