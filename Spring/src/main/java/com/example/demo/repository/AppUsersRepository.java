package com.example.demo.repository;

import com.example.demo.model.AppUsers;
import org.springframework.data.jpa.repository.JpaRepository;


/** When you extend JpaRepository, you give it two pieces of information:
- The entity type tells Spring which table this repository works with.
- The id type (Long) tells Spring what type the primary key is, so it can build "find by id" correctly.
So here its -> ...extends JpaRepository<AppUsers, Long>
**/
public interface AppUsersRepository extends JpaRepository<AppUsers, Long> {

}
