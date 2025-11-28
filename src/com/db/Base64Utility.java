package com.db;

import java.util.prefs.AbstractPreferences;
import java.util.prefs.BackingStoreException;

/**
 * Utility class for Base-64 decoding.<br/>
 * 
 * @author Lawrence Lee, date: 2019-11-04
 */
public class Base64Utility {
	private static final Base64Preferences PREF = new Base64Preferences();

	private Base64Utility() {
	}
	
	public static String encode(byte[] plain) {
		String result = null;
		synchronized(PREF) {
			PREF.putByteArray(null, plain);
			result = PREF.temp;
			PREF.temp = null;
		}
		return result;
	}
	
	public static byte[] decode(String encoded) {
		return PREF.getByteArray(encoded, null);
	}
	
	/**
	 * This implementation DO NOT follow java.util.prefs.Preference contract.<br/>
	 * It is just for using the java.util.prefs.Base64 encode/decode methods called
	 * by putByteArray/getByteArray internally.<br/><br/>
	 * 
	 * Reference: https://stackoverflow.com/questions/5908574/base64-decoding-using-jdk6-only
	 */
	private static class Base64Preferences extends AbstractPreferences {
		private String temp = null;
		
		protected Base64Preferences() {
			super(null, "");
		}

		/**
		 * Override put() method to store the argument "value" in instance field "temp" directly.<br/>
		 * Should remove the value by "InvalidPreferences.temp = null" immediately after use.<br/>
		 * 
		 * @param key ignored
		 * @param value store into InvalidPreferences.temp
		 */
		public void put(String key, String value) {
			temp = value;
		}

		/**
		 * Override get() method to return the argument "key" directly.<br/>
		 * 
		 * @param key returned directly
		 * @param def ignored
		 * @return key
		 */
		public String get(String key, String def) {
			return key;
		}
		
		/* 
		 * Let all the following the abstract methods unimplemented because they are not in use.
		 */
		protected void putSpi(String key, String value) {
			// ignored.
		}

		protected String getSpi(String key) {
			// ignored.
			return null;
		}

		protected void removeSpi(String key) {
			// ignored.
		}

		protected void removeNodeSpi() throws BackingStoreException {
			// ignored.
		}

		protected String[] keysSpi() throws BackingStoreException {
			// ignored.
			return null;
		}

		protected String[] childrenNamesSpi() throws BackingStoreException {
			// ignored.
			return null;
		}

		protected AbstractPreferences childSpi(String name) {
			// ignored.
			return null;
		}

		protected void syncSpi() throws BackingStoreException {
			// ignored.
		}

		protected void flushSpi() throws BackingStoreException {
			// ignored.
		}
	}
}
