package org.springframework.web.filter;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;

/**
 * Custom implementation of ShallowEtagHeaderFilter that uses SHA-512 for ETag generation.
 * This implementation is compatible with Spring Framework 6.x.
 */
public class Sha512ShallowEtagHeaderFilter extends ShallowEtagHeaderFilter {

	/**
	 * Custom method to generate ETag using SHA-512.
	 * Note: This is not overriding any method in the parent class.
	 */
	protected String generateSha512ETag(byte[] body) {
		final HashCode hash = Hashing.sha512().hashBytes(body);
		return "\"" + hash + "\"";
	}
}
