package io.urls.users;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.urls.config.OpenApiConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Tag(name = "Users", description = "Handle users")
@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = OpenApiConfig.AUTHORIZATION)
public class UsersController {

	private final UsersService usersService;

	@GetMapping("/users")
	@Operation(summary = "Query all users")
	public synchronized List<Users> queryForUsers(@RequestParam(required = false) String email,
			@RequestParam(required = false) String preferredUsername) {
		if (email == null && preferredUsername == null) {
			try (Stream<Users> s = usersService.streamAllUsers()) {
				return s.toList();
			}
		}

		if (email == null && preferredUsername != null) {
			try (Stream<Users> s = usersService.streamUsersByPreferredUsername(preferredUsername)) {
				return s.toList();
			}
		}

		if (email != null && preferredUsername == null) {
			// Explicit conversion to list since there can only be one record
			// with a given email
			try {
				Users user = usersService.readUserByEmail(email);
				return user != null ? List.of(user) : List.of();
			} catch (Exception e) {
				return List.of();
			}
		}

		try (Stream<Users> s = usersService.streamUsers(email, preferredUsername)) {
			return s.toList();
		}

	}

	@GetMapping("/users/{id}")
	@Operation(summary = "Retrieve single user data by id")
	public synchronized Users retrieveUserById(@PathVariable int id) {
		return usersService.readUserById(id);
	}

	@PostMapping("/users")
	@Operation(summary = "Insert currently logged user into database")
	public synchronized Users register() {
		return usersService.getOrCreateUser();
	}

	@PutMapping("/users/me/username")
	@Operation(summary = "Update currently logged user's username")
	public synchronized Users updateUsername(@RequestParam String newUsername) {
		String currentUserName = usersService.getOrCreateUser().getPreferredUsername();
		System.out.println("USER " + currentUserName + " CHANGED TO: " + newUsername);
		return usersService.updateUsername(newUsername);
	}

}
