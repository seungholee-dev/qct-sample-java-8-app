package org.springframework.web.filter;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;

public class Sha512ShallowEtagHeaderFilter extends ShallowEtagHeaderFilter {

	// Custom implementation for SHA-512 based ETag generation
	// Method signature updated for Spring Boot 3.x compatibility
	protected String generateETagHeaderValue(String value) {
		final HashFunction hashFunction = Hashing.sha512();
		final HashCode hash = hashFunction.hashString(value, java.nio.charset.StandardCharsets.UTF_8);
		return "\"" + hash + "\"";
	}
}
