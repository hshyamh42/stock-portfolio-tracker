package com.angelbroking.repository;

import com.angelbroking.entity.User;
import com.angelbroking.entity.WatchSymbol;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface UserRepository extends CrudRepository<User, Long> {

    User findByUsername(String username);

}
