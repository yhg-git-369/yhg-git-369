package com.db;

public class CryptoUtility {
	public static void main(String[] args) {
//		String password = "Huawei@123";
//		String password = "P@ssw0rd1234";
		String password = "Avaya@123";
		String encrypt = encrypt(password, "JL>6UbUWYe(b;}i0ku1fCSo+UO==kzA^", "M`8`O>Cm8aVg`YIH", "|[FYfEN5)Ow285xD");
		String decrypt = decrypt(encrypt, "JL>6UbUWYe(b;}i0ku1fCSo+UO==kzA^", "M`8`O>Cm8aVg`YIH", "|[FYfEN5)Ow285xD");
		System.out.println(encrypt);
//		System.out.println(decrypt);
	}
	public static String decrypt(String encrypted, String key, String salt, String iv) {
		try {
			CryptoHelper helper = new CryptoHelper(key, salt, iv);
			byte[] decoded = Base64Utility.decode(encrypted);
			byte[] decrypted = helper.getCipher().doFinal(decoded);
			return new String(decrypted, "UTF-8");
		} catch (Exception e) {
			throw new IllegalArgumentException("error on decrypting string at startup.", e);
		}
	}
	
	public static String encrypt(String plaintext, String key, String salt, String iv) {
		try {
			CryptoHelper helper = new CryptoHelper(key, salt, iv);
			byte[] plainbytes = plaintext.getBytes("UTF-8");
			byte[] encrypted = helper.getCipher(false).doFinal(plainbytes);
			String encoded = Base64Utility.encode(encrypted);
			return encoded;
		} catch (Exception e) {
			throw new IllegalArgumentException("error on decrypting string at startup.", e);
		}
	}
}
