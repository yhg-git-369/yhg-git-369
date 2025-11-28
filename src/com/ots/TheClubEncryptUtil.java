package com.ots;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

// encryption util for the club api
public class TheClubEncryptUtil {

	public static final String HMACSHA512 = "HmacSHA512";


	public static final String       CHARS      = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
	public static final String       INITVECTOR = "ttYoCVAj9UbiHbYL";
	public static final SecureRandom rnd        = new SecureRandom();
	public static final String       DELIMITED  = "|;|";

	public static final String AES_MODE = "AES/CBC/PKCS5PADDING";
	
	/*
	 * TheClub_Q1=198eecfd0d154845
	 * TheClub_Q2=04cfa235944241fd
	 * TheClub_Q3=bbee5a562810437d
	 * TheClub_Q4=9041bc0c94834846
	 */
	/**
	 *
	 * @param secret     16 character
	 * @param initVector 16 character always changed
	 * @param text
	 * @return
	 */
	public static String encryptAES(String secret, String text,String initVector) throws Exception {
		SecretKeySpec skeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "AES");
		IvParameterSpec iv = new IvParameterSpec(initVector.getBytes(StandardCharsets.UTF_8));
		Cipher cipher = Cipher.getInstance(AES_MODE);
		cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
		byte[] digest = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
		byte[] encodeBase64 = Base64.getEncoder().encode(digest);
		return new String(encodeBase64, StandardCharsets.UTF_8);
	}

	/**
	 *
	 * @param secret     16 character
	 * @param initVector 16 character always changed
	 * @return
	 */
	public static String decryptAES(String secret, String encrypted,String initVector) throws Exception {
		SecretKeySpec skeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "AES");
		IvParameterSpec iv = new IvParameterSpec(initVector.getBytes(StandardCharsets.UTF_8));
		Cipher cipher = Cipher.getInstance(AES_MODE);
		cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
		byte[] original = cipher.doFinal(Base64.getDecoder().decode(encrypted));
		return new String(original, StandardCharsets.UTF_8);
	}
	
}
