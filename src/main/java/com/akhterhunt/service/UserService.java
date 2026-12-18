package com.akhterhunt.service;

import com.akhterhunt.dto.RegisterDTO;
import com.akhterhunt.entity.User;

public interface UserService {

    User registerUser(RegisterDTO dto);
}