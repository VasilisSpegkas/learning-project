package com.example.demo.controller;

import com.example.demo.model.AppUsers;
import com.example.demo.repository.AppUsersRepository;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


// Tells Spring: this class answers web requests, and whatever its methods return
// is automatically converted to JSON and sent back to the caller
@RestController
public class AppUsersController {

    // Spring builds the repository at startup and hands it to us here (we never create it ourselves)
    // The repository is our only link to the database table
    @Autowired
    private AppUsersRepository appUsersRepository;

    // GET /app-users -> return every user in the table
    @GetMapping("/app-users")
    public List<AppUsers> getUsers() {
        // findAll() runs "SELECT * FROM app_users" and turns each row into an AppUsers object
        // Spring then converts the list into a JSON array for the response
        return appUsersRepository.findAll();
    }

    // POST /app-users -> add a new user
    @PostMapping("/app-users")
    // @RequestBody: Spring reads the JSON sent by the caller (e.g. {"name": "Maria"})
    // and fills an AppUsers object with it, using the setters Lombok generated
    public AppUsers addNewUser(@RequestBody AppUsers appUser) {
        // Set any 'rogue' id sent from outside to null, so it is ignored, to prevent scenarios where
        // an id that already exists is sent forcing save() would to edit that row instead of adding a new one
        // With a null id, save() always inserts a new row and the database picks the id
        appUser.setId(null);
        // save() runs the INSERT and returns the stored user, now including its new id
        // Spring sends that user back as JSON, so the frontend can show it right away
        return appUsersRepository.save(appUser);
    }

    // PUT /app-users/{id} -> update the user using its id
    // {id} in the path is a placeholder: whatever number is in the URL ends up in "id" below
    @PutMapping("/app-users/{id}")
    // @RequestBody: the new data arrives as JSON in the body
    // @PathVariable: the id is taken from the URL
    public AppUsers updateUser(@RequestBody AppUsers appUser, @PathVariable Long id) {
        // The new name is required. If it's missing, empty, or only spaces, stop here
        // Throwing ResponseStatusException makes Spring reply with that HTTP status (400 = bad request)
        if (!StringUtils.hasText(appUser.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        // findById() returns an Optional: either the user, or "nothing found"
        // orElseThrow() gives us the user, or throws a 404 (not found) if there is none with this id
        AppUsers existingUser = appUsersRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        // Copy only the name from the request onto the row we loaded from the database
        // This way the id in the URL decides which user changes, never an id in the body
        existingUser.setName(appUser.getName());

        // The object already has an id, so save() runs an UPDATE instead of an INSERT
        // It returns the updated user, which Spring sends back as JSON
        return appUsersRepository.save(existingUser);
    }

}