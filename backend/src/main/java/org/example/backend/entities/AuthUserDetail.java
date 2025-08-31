package org.example.backend.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;

@Getter
@Setter // เพิ่ม @Setter เพื่อให้สามารถ set ค่าได้หากจำเป็น
public class AuthUserDetail extends org.springframework.security.core.userdetails.User {
    private Integer id;
    private String nickname;
    private String email;
    private String role;

    // Constructor หลักที่รับค่าทั้งหมด
    public AuthUserDetail(Integer id, String nickname, String email, String username, String password,
                          String role , Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
        this.nickname = nickname;
        this.email = email;
        this.role = role;
    }

    // Constructor ที่มี Default เป็น ArrayList
    public AuthUserDetail(Integer id, String nickname, String email, String username, String password,String role) {
        this(id, nickname, email, username, password,role, new ArrayList<>());
    }
}