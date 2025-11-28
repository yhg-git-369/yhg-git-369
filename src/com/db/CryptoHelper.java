package com.db;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.ShortBufferException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class CryptoHelper {
	private final String key;
	private final String salt;
	private final String iv;
	
	private final byte[] keyBytes;
	private final byte[] saltBytes;
	private final byte[] ivBytes;
	
	public CryptoHelper(String key, String salt, String iv) throws IllegalArgumentException {
		final String charset = "UTF-8";
		this.key = key;
		this.salt = salt;
		this.iv = iv;
		validate();
		try {
			this.keyBytes = key.getBytes(charset);
			this.saltBytes = salt.getBytes(charset);
			this.ivBytes = iv.getBytes(charset);
		} catch (UnsupportedEncodingException e) {
			throw new ExceptionInInitializerError(e);
		}
	}
	
	public Cipher getCipher()
			throws InvalidKeyException, ShortBufferException, IllegalStateException
			, NoSuchAlgorithmException, InvalidAlgorithmParameterException, NoSuchPaddingException {
		return getCipher(true);
	}
	
	public Cipher getCipher(boolean decrypt)
			throws InvalidKeyException, ShortBufferException, IllegalStateException
			, NoSuchAlgorithmException, InvalidAlgorithmParameterException, NoSuchPaddingException {
		final String algorithm = "AES/CBC/PKCS5PADDING";
		SecretKeySpec skeySpec = getSecretKeySpec();
		IvParameterSpec ivSpec = getIV();
		int mode = decrypt? Cipher.DECRYPT_MODE : Cipher.ENCRYPT_MODE;
		
		Cipher cipher = Cipher.getInstance(algorithm);
		cipher.init(mode, skeySpec, ivSpec);
		return cipher;
	}
	
	private void validate() throws IllegalArgumentException {
		String errorMsg = null;
		if (key == null || key.length() != 32) {
			errorMsg = "The length of secure key should be 32.";
		} else if (salt == null || salt.length() < 8) {
			errorMsg = "The lenght of salt should be at least 8.";
		} else if (iv == null || iv.length() != 16) {
			errorMsg = "The length of iv should be 16.";
		}
		if (errorMsg != null) {
			throw new IllegalArgumentException(errorMsg);
		}
	}
	
	private SecretKeySpec getSecretKeySpec() throws InvalidKeyException, ShortBufferException
			, IllegalStateException, NoSuchAlgorithmException {
		// should be same behavior as using PBKDF2WITHHMACSHA256
		final int iterationCount = 65536;
		final int keySize = 256;
		final String scheme = "AES";
		byte[] tmp = new PBKDF2Helper().generateDerivedKey(
			this.keyBytes, this.saltBytes, iterationCount, keySize);
		SecretKeySpec skeySpec = new SecretKeySpec(tmp, scheme);
		return skeySpec;
	}
	
	private IvParameterSpec getIV() {
		return new IvParameterSpec(this.ivBytes);
	}
}
