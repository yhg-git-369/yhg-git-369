package com.db;

import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.SecretKeySpec;

/**
 * This package-private class copies the key-derivation function from Bouncy Castle
 * so to use algorithm like PBKDF2WITHHMACSHA256 for key derivation without upgrading Java.<br/>
 * HMACSHA256 is used by default that is available since Java 1.5.<br/>
 * Code copying should be okay since the license of Bouncy Castle is MIT.<br/><br/>
 * 
 * GitHub: https://github.com/bcgit/bc-java<br/>
 * Reference to class: org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator
 */
class PBKDF2Helper {
	private final String algo;
	private final Mac hMac;
	private byte[] state;
	
	/**
	 * Default constructor using HMACSHA256 as key-derivation algorithm
	 * @throws NoSuchAlgorithmException
	 */
	PBKDF2Helper() throws NoSuchAlgorithmException {
		this("HMACSHA256"); // algorithm available since Java 1.5
	}

	/**
	 * Constructor with specific key-derivation algorithm
	 * @throws NoSuchAlgorithmException
	 */
	PBKDF2Helper(String algo) throws NoSuchAlgorithmException {
		this.algo = algo;
		this.hMac = Mac.getInstance(this.algo);
		this.state = new byte[hMac.getMacLength()];
	}
	
	/**
	 * Generate a key derived from the original key, salt, and iteration count.
	 * 
	 * @param key
	 * @param salt
	 * @param iterationCount
	 * @param keySize
	 * @return byte array of derived key.
	 * 
	 * @throws InvalidKeyException
	 * @throws ShortBufferException
	 * @throws IllegalStateException
	 */
	byte[] generateDerivedKey(byte[] key, byte[] salt, int iterationCount, int keySize)
			throws InvalidKeyException, ShortBufferException, IllegalStateException {
		keySize = keySize / 8;
		byte[] dKey = K(key, salt, iterationCount, keySize);
		byte[] nKey = new byte[keySize];
		System.arraycopy(dKey, 0, nKey, 0, keySize);
		return nKey;
	}
	
	private byte[] K(byte[] key, byte[] salt, int iterationCount, int dkLen)
			throws InvalidKeyException, ShortBufferException, IllegalStateException {
		int hLen = this.hMac.getMacLength();
		int l = (dkLen + hLen - 1) / hLen;
		byte[] iBuf = new byte[4];
		byte[] outBytes = new byte[l * hLen];
		int outPos = 0;

		Key param = new SecretKeySpec(key, this.algo);

		this.hMac.init(param);

		for (int i = 1; i <= l; i++) {
			// Increment the value in 'iBuf'
			int pos = 3;
			while (++iBuf[pos] == 0) {
				--pos;
			}

			F(salt, iterationCount, iBuf, outBytes, outPos);
			outPos += hLen;
		}

		return outBytes;
	}

	private void F(byte[] S, int c, byte[] iBuf, byte[] out, int outOff)
			throws ShortBufferException, IllegalStateException {
		if (c == 0) {
			throw new IllegalArgumentException("iteration count must be at least 1.");
		}

		if (S != null) {
			this.hMac.update(S, 0, S.length);
		}

		this.hMac.update(iBuf, 0, iBuf.length);
		this.hMac.doFinal(this.state, 0);

		System.arraycopy(this.state, 0, out, outOff, this.state.length);

		for (int count = 1; count < c; count++) {
			this.hMac.update(this.state, 0, this.state.length);
			this.hMac.doFinal(this.state, 0);

			for (int j = 0; j != this.state.length; j++) {
				out[outOff + j] ^= this.state[j];
			}
		}
	}
}
