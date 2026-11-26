/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.lifezone.repository;

import com.mycompany.lifezone.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // find user by email
    public User findByEmail(String email) {
        String sql = "select id, email, password, username, security_question, security_answer, create_time, update_time "
                   + "from `user` where email = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), email);
        } catch (EmptyResultDataAccessException e) {
            // no user found
            return null;
        }
    }

    // find user by username
    public User findByUsername(String username) {
        String sql = "select id, email, password, username, security_question, security_answer, create_time, update_time "
                   + "from `user` where username = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), username);
        } catch (EmptyResultDataAccessException e) {
            // no user found
            return null;
        }
    }

    // find user by id
    public User findById(Long id) {
        String sql = "select id, email, password, username, security_question, security_answer, create_time, update_time "
                   + "from `user` where id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), id);
        } catch (EmptyResultDataAccessException e) {
            // no user found
            return null;
        }
    }

    // find user by email + security question + answer (for reset password)
    public User findByEmailAndSecurityInfo(String email, String securityQuestion, String securityAnswer) {
        String sql = "select id, email, password, username, security_question, security_answer, create_time, update_time "
                   + "from `user` where email = ? and security_question = ? and security_answer = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(User.class), email, securityQuestion, securityAnswer);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // insert new user
    public int insert(User user) {
        String sql = "insert into `user`(email, username, password, security_question, security_answer, create_time, update_time) "
                   + "values (?,?,?,?,?,now(),now())";
        return jdbcTemplate.update(sql,
                user.getEmail(),
                user.getUsername(),
                user.getPassword(),
                user.getSecurityQuestion(),
                user.getSecurityAnswer()
        );
    }

    // update user password (reset password)
    public int updatePassword(User user) {
        String sql = "update `user` set password = ?, update_time = now() where id = ?";
        return jdbcTemplate.update(sql, user.getPassword(), user.getId());
    }
    
    // update username
    public int updateUsername(User user) {
       String sql = "update `user` set username = ?, update_time = now() where id = ?";
       return jdbcTemplate.update(sql, user.getUsername(), user.getId());
}

}