package io.urls.links;

import java.math.BigInteger;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

/**
 * Utility class for generating and decoding short URLs.
 * It uses a Base58 alphabet to avoid ambiguous characters and applies a modular
 * multiplicative inverse to obfuscate sequential IDs into pseudo-random looking
 * strings. It guarantees uniquenes and thus we can avoid checking if this
 * random URL is taken or not.
 * Supports upto 38 Bilion URLS.
 */
@Component
@RequiredArgsConstructor
public class LinksRandomGenerator {

	private final LinksComponent linksComponent;

	private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz123456789";
	private static final int BASE = ALPHABET.length();
	// Combination Spaces: 58^6
	private static final long MAX_COMBINATIONS = 38_068_692_544L;
	// Coprime with MAX_COMBINATIONS counter
	private static final long MULTIPLIER = 23_527_994_333L;
	private static final long INVERSE = BigInteger.valueOf(MULTIPLIER)
			.modInverse(BigInteger.valueOf(MAX_COMBINATIONS))
			.longValue();

	private static final int LENGTH = 6;

	/**
	 * Calculates (a * b) % m without overflowing 64-bit long.
	 * This uses a floating-point trick to estimate the quotient and relies on
	 * 64-bit integer overflow properties to calculate the remainder.
	 *
	 * @param a - first number to multiply
	 * @param b - second number to multiply
	 * @param m - the modulo
	 * @return (a * b) % m
	 */
	private static long mulMod(long a, long b, long m) {
		// 1. Estimate the integer quotient. Double has 53 bits of precision,
		// which is sufficient since m (~3.8 * 10^10) takes about 36 bits.
		long q = (long) ((double) a * (double) b / (double) m);

		// 2. Calculate the remainder. Although a*b and q*m may overflow the long range,
		// their difference remains mathematically EXACT because Java's long overflow
		// behaves as modulo 2^64.
		long r = (a * b) - (q * m);

		// 3. Correct potential floating-point precision errors (typically max ±1)
		while (r < 0) {
			r += m;
		}
		while (r >= m) {
			r -= m;
		}

		return r;
	}

	/**
	 * Maps a sequential identifier from the database to a 6-character pseudo-random
	 * base 58 URL
	 * 
	 */
	public String generateRandomShortURL() {
		long id = linksComponent.getNextGlobalCounterValue();

		if (id < 0 || id >= MAX_COMBINATIONS) {
			throw new IllegalArgumentException("ID out of allowed range: [0, " + (MAX_COMBINATIONS - 1)
					+ "]! Please consider increasing the URL length");
		}

		long scrambledId = mulMod(id, MULTIPLIER, MAX_COMBINATIONS);
		StringBuilder sb = new StringBuilder(LENGTH);
		for (int i = 0; i < LENGTH; i++) {
			int remainder = (int) (scrambledId % BASE);
			sb.append(ALPHABET.charAt(remainder));
			scrambledId /= BASE;
		}

		return sb.reverse().toString();
	}

	/**
	 * Returns the original identifier based on the 6-character URL.
	 * Added here for WNE students and for the problems of the future generations
	 */
	public long decode(String shortUrl) {
		if (shortUrl == null || shortUrl.length() != LENGTH) {
			throw new IllegalArgumentException("Invalid URL length. Required characters: " + LENGTH);
		}

		long scrambledId = 0;
		for (int i = 0; i < LENGTH; i++) {
			int index = ALPHABET.indexOf(shortUrl.charAt(i));
			if (index == -1) {
				throw new IllegalArgumentException("Invalid character in URL: " + shortUrl.charAt(i));
			}
			scrambledId = scrambledId * BASE + index;
		}

		// Reverse the permutation using the calculated modular inverse
		return mulMod(scrambledId, INVERSE, MAX_COMBINATIONS);
	}

}
