package com.miniproject.crudapp.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@Table(name="users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id ;
    @Column(name="username")
    private String identifier;
    @Column(name="password")
    private String password;
    @Column(name="email")
    private String email;
    @CreationTimestamp
    @Column(name="created_at")
    private Timestamp createdAt;
    @OneToMany(mappedBy = "user", cascade ={CascadeType.DETACH,CascadeType.MERGE,
                                            CascadeType.PERSIST,CascadeType.REFRESH})
    @JsonManagedReference
    private List<Item> items = new ArrayList<>();

    public User(String identifier,String email ,String password) {
        this.identifier = identifier;
        this.email = email;
        this.password = password;
    }

    public void addItem(Item item){
        if(items==null){
            items = new ArrayList<>();
        }
        items.add(item);
        item.setUser(this);
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();
    }

    @Override
    public String getUsername() {
        return identifier;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
