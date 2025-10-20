    package com.miniproject.crudapp.controller;

    import com.miniproject.crudapp.dto.LoginRequest;
    import com.miniproject.crudapp.dto.RegisterRequest;
    import com.miniproject.crudapp.models.User;
    import com.miniproject.crudapp.service.AuthService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/api/auth")
    public class UserController {

        private AuthService authService;
        @Autowired
        public UserController(AuthService authService){
            this.authService = authService;
        }


        @PostMapping("/register")
        public ResponseEntity<String> createUser(@RequestBody RegisterRequest registerRequest){
            return authService.registerUser(registerRequest);
        }

        @PostMapping("/login")
        public ResponseEntity<String> loginUser(@RequestBody LoginRequest loginRequest){
            return authService.userLogin(loginRequest);
        }

        @GetMapping("/users/{userId}")
        public ResponseEntity<User> getUserById(@PathVariable int userId){
            return authService.findUserById(userId);
        }

        @GetMapping("/users")
        public List<User> getAllUsers(){
            return authService.findAllUsers();
        }

        @DeleteMapping("/users/{userId}")
        public ResponseEntity<String> deleteUser(@PathVariable int userId){
            return authService.deleteUser(userId);
        }
    }
