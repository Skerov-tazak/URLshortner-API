package io.urls;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = { DbContextInitializer.class })
public class StressIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	private static final int NUM_USERS = 30;
	private static final int OPERATIONS_PER_USER = 80;
	private static final int THREAD_POOL_SIZE = 15;

	private final Random random = new Random();
	private final AtomicInteger successCount = new AtomicInteger(0);
	private final AtomicInteger failureCount = new AtomicInteger(0);

	@Test
	public void fullIntegrationStressTest() throws InterruptedException {
		ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
		CountDownLatch latch = new CountDownLatch(NUM_USERS);

		List<String> globalShortUrls = new CopyOnWriteArrayList<>();
		List<String> activeUsernames = new CopyOnWriteArrayList<>();

		for (int i = 0; i < NUM_USERS; i++) {
			final int userId = i;
			executor.submit(() -> {
				String email = "stress_user_" + userId + "@example.com";
				String baseUsername = "stress_user_" + userId;
				activeUsernames.add(baseUsername);

				// 1. Register User
				try {
					mockMvc.perform(post("/users")
							.with(jwt().jwt(j -> j
									.claim("email", email)
									.claim("given_name", "Stress" + userId)
									.claim("family_name", "Tester" + userId)
									.claim("name", "Stress Tester " + userId)
									.claim("preferred_username", baseUsername))))
							.andExpect(status().isOk());
				} catch (Exception e) {
					System.err.println("Registration failed for user " + userId + ": " + e.getMessage());
					failureCount.incrementAndGet();
					latch.countDown();
					return;
				}

				List<String> myShortUrls = new ArrayList<>();
				final String[] currentUsername = { baseUsername };

				for (int j = 0; j < OPERATIONS_PER_USER; j++) {
					try {
						int action = random.nextInt(9);
						switch (action) {
							case 0: // Shorten a random URL
								String longUrl = "https://example.com/" + userId + "/" + j + "/"
										+ random.nextInt(1000000);
								String shortUrl = mockMvc.perform(post("/link")
										.param("url", longUrl)
										.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
												currentUsername[0]))))
										.andExpect(status().isOk())
										.andReturn().getResponse().getContentAsString();
								myShortUrls.add(shortUrl);
								globalShortUrls.add(shortUrl);
								break;

							case 1: // Shorten a specific URL (custom)
								String customLong = "https://custom.com/" + userId + "/" + j + "/"
										+ random.nextInt(1000000);
								String customShort = "custom_" + userId + "_" + j + "_" + random.nextInt(10000);
								mockMvc.perform(post("/short_link")
										.param("url", customLong)
										.param("shortened", customShort)
										.param("overwrite", "true")
										.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
												currentUsername[0]))))
										.andExpect(status().isOk());
								break;

							case 2: // Redirect (Access link)
								if (!globalShortUrls.isEmpty()) {
									String toAccess = globalShortUrls.get(random.nextInt(globalShortUrls.size()));
									mockMvc.perform(get("/redirect/" + toAccess))
											.andExpect(status().isOk());
								}
								break;

							case 3: // Rename link
								if (!myShortUrls.isEmpty()) {
									String old = myShortUrls.get(random.nextInt(myShortUrls.size()));
									String wanted = "renamed_" + userId + "_" + random.nextInt(1000000);
									mockMvc.perform(put("/link")
											.param("shortened", old)
											.param("wanted", wanted)
											.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
													currentUsername[0]))))
											.andExpect(status().isOk());
									myShortUrls.remove(old);
								}
								break;

							case 4: // SUCCESSFUL Change username + SANDWICH
								String oldUser = currentUsername[0];

								// Sandwich Part 1: Legal shortening BEFORE
								String preUrl = "https://sandwich-pre.com/" + userId + "/" + j;
								mockMvc.perform(post("/link").param("url", preUrl)
										.with(jwt().jwt(
												j2 -> j2.claim("email", email).claim("preferred_username", oldUser))))
										.andExpect(status().isOk());

								// The Core: Change name
								String newUser = "user_" + userId + "_" + random.nextInt(1000000);
								mockMvc.perform(put("/users/me/username")
										.param("newUsername", newUser)
										.with(jwt().jwt(
												j2 -> j2.claim("email", email).claim("preferred_username", oldUser))))
										.andExpect(status().isOk());

								currentUsername[0] = newUser;
								activeUsernames.remove(oldUser);
								activeUsernames.add(newUser);

								// Sandwich Part 2: Legal shortening AFTER
								String postUrl = "https://sandwich-post.com/" + userId + "/" + j;
								mockMvc.perform(post("/link").param("url", postUrl)
										.with(jwt().jwt(
												j2 -> j2.claim("email", email).claim("preferred_username", newUser))))
										.andExpect(status().isOk());

								successCount.addAndGet(2); // Account for the sandwich extra calls
								break;

							case 5: // FAILED Change username (try to steal another user's name)
								if (activeUsernames.size() > 1) {
									String targetName = activeUsernames.get(random.nextInt(activeUsernames.size()));
									if (!targetName.equals(currentUsername[0])) {
										mockMvc.perform(put("/users/me/username")
												.param("newUsername", targetName)
												.with(jwt().jwt(j2 -> j2.claim("email", email)
														.claim("preferred_username", currentUsername[0]))))
												.andExpect(status().isBadRequest());
									}
								}
								break;

							case 6: // Illegal-ish: Shorten an already shortened link
								if (!globalShortUrls.isEmpty()) {
									String shortAsLong = "http://localhost:8080/redirect/"
											+ globalShortUrls.get(random.nextInt(globalShortUrls.size()));
									mockMvc.perform(post("/link")
											.param("url", shortAsLong)
											.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
													currentUsername[0]))))
											.andExpect(status().isOk());
								}
								break;

							case 7: // Get summary
								mockMvc.perform(get("/current_user_links_summary")
										.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
												currentUsername[0]))))
										.andExpect(status().isOk());
								break;

							case 8: // Shorten a very long URL
								StringBuilder sb = new StringBuilder("https://example.com/");
								for (int k = 0; k < 500; k++)
									sb.append("a");
								mockMvc.perform(post("/link")
										.param("url", sb.toString())
										.with(jwt().jwt(j2 -> j2.claim("email", email).claim("preferred_username",
												currentUsername[0]))))
										.andExpect(status().isOk());
								break;
						}
						successCount.incrementAndGet();
					} catch (Exception e) {
						failureCount.incrementAndGet();
					}
				}
				latch.countDown();
			});
		}

		boolean completed = latch.await(20, TimeUnit.MINUTES);
		executor.shutdown();
		executor.awaitTermination(1, TimeUnit.MINUTES);

		System.out.println("Sandwiched Stress Test Completed.");
		System.out.println("Successes: " + successCount.get());
		System.out.println("Failures: " + failureCount.get());

		if (!completed) {
			throw new RuntimeException("STRESS TEST TIMED OUT - POTENTIAL DEADLOCK OR HANG!");
		}
	}
}
