package com.test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

// encryption util for the club api
public class EncryptUtil {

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
	
	public static void main(String[] args) throws Exception {
		// built the data with input parameters
		
		System.out.println("rnd:="+rnd);
		String data = "{\"username\":\"pdivr\",\"password\":\"passivr\",\"source\":\"IVR\",\"lang\":\"EN\""
				+ ",\"searchType\":\"DOCUMENT\",\"memberId\":\"\" ,\"idDocType\":\"HKID\",\"idDocNum\":\"5332700\"}";
		
		// encrypt the data part
		String data_e = encryptAES("9041bc0c94834846", data, "cc814895832b4eca");
		
		// encode the whole request
		String data_f = "{\"data\":\"" + data_e + "\",\"iv\":\"cc814895832b4eca\",\"keyLabel\":\"TheClub_Q4\"}";
		String data_f2 = Base64.getEncoder().encodeToString(data_f.getBytes(StandardCharsets.UTF_8));
		System.out.println("11=:"+data_f2);
		
		// check the encrypted data in request
		System.out.println("22=:"+data_e);
		String decrypted = decryptAES("9041bc0c94834846", data_e, "cc814895832b4eca");
		System.out.println("33=:"+decrypted);
		
		// decode the response and then decrypt the data part
//		String result_e = "eyJkYXRhIjoieFQxYU9yS0twZGZ5WGRPWEIzcGcrZXlJZTFZM2pjcWxhWUFJcXJPZE5LeXdXRmt0K3FabGN5Q21Uc3Q4amNWY2U0R0JHZjV4dnlpUDZvWEtpTG15Q244WEhxT2ZKaXBvNzNBNW5GdWFod0kwaTVHSlJ2VisvS2NiR2JNM2Z4WUtXK3NoSXFKOVVEcHdLZWk2Mnc1YTYwRGNQSk5pODNLcE1OWVgzUmZwN3FwemNGUkxrd3JxS05MRzlKSnhpcEZid2NWaU9XQnVNNEJiRFE3UFVMRU50Nkh1TjhsSFdEKzFQeFQ0Y0U5MGxnU29VUzl1UlpOS0MvWlJyOFRrUm5oWWIzM3FCN084RWRlaDR6MDk4RVJqbkc1dVNJQVNvNXNXWERneElnQ3lRQ0szcU5MZnNIbzBJcFRlQmhsRkUwZnVsdURVM3RkT20xd2txOWtUbTZXRStXV2pJVmxsdGI3VGUvd25GaWdibmFkOWdlYlJZczhGSFQzT0s4QkpuZnBQYWZCRUM1bVlOcGt0UE1sSlEwcThvMlZLaTZIcVcra3hFTWNMSzlQcjJKSjVtbnZ1ZGQ0aExtMmpoT0Q1VERsY2VDNDMxTHQrN2dmblQ3aEIrbENzUjVpa0R4U3BZVEQ0bFZMUHViYWw1MGVmSGU2QTk3UXl6NHYwWjUyTk1menZqdWRLT29UUUpDMGZmTkw4dXdPSENhSmY4WVdpeHJkUDNrNFB5bUxFK2pHS20xdkswZ3NjN2Z5VDdRVm9tbU0wcU1MRWxDZFN5a1BPMzRrMjVlL2hoTHpFNDRGZzNtSXJXaHJhZWZxOGNHK2ltTjlZRmR5czRUdml3Y0YwTTdRMk5JN0pMZnFzYXdVYUFHS0cxeDR2YzJ2QS9wTWdSMXpQdmpPcGF3VE1sUjV5TXV1UGFFdTY0ZmV6Z0swblJGQ2RncktRSTFQUS83WkFlY0tWZGI5WWZHV1k4a1VqN0I1d1phNFZsM2xYQ3lQQWpDcEhXK1MvVnpYbG5tYnVvR1B0ckJ3RkRRZUR0U2xFMHhBUFkvNU5RMU1TZ0lkV1FZYU1kVnNqQ3EwUjRiUTFTZUl6enJJZ0VwV1AzUUtIU1lkT1N6Mnl0eG5VVVlkUVBWRTN5SUhQczdWT2t4M1RjQVFwSkw1YnNOd3lSVUlWZ0U4cHc3b0NpaUdTN2hVSU1kcitwNWpuNTB2MlZ6RE1acGZKVXJSenJFUkZVRDZOV3YzZUZPbEV1bm9MV3h5WVlsbmFyaDhSUGoxUzJhc3cxdXVRbk9sSGxhc3ZYNXFjNUhuTGZhVzRJZXBVYUxTcFNvWXhCWVUwbDdKTlRlbXR1bEFZQTRVTENHOGZQcUFNN0Z6ciIsIml2IjoiYjZhNTk0ZjEyMTI0NDRhMyIsImtleUxhYmVsIjoiVGhlQ2x1Yl9RNCJ9";
		String result_e = "eyJkYXRhIjoiWUJBRG15czRmeHRuSGwwR1BvanhFWjNPR2VqTTJzRGR3Z0VzOEFJTGpRUUxpNXNQQ1ZwNEFvQ01ENmZ5b2xCVWQ3RGRicHBiMEF0NTVoNG1PaTZwM1lMeFVJYlFodlpsMkJsUHAwbkVQRmU0a0xHcEFXSkdrVzhUSk01Ui9YVjNFVjlyNlpDR3d4REVNTHQ0a0xMVWJlUEVQRk1sK2dIcVI5bFVjNTdvbFFOc2NGZVp6TFoyV1pmMHZpdWlKZWRIdVZLN0c3NURCTGN5YlFuQTJ3QmVMU292eTJMODBFMkZJdjQwdW9SWHNLMDRZSStFbFp0UTJVaHF0ZHZCNnR3ZWJuSFRtRUdiZThDTTVFM1NzS0tpVFhkOVhZb0NFRzMvUXlUZWZTbzVsclg1OWRQNUhIY0VQRlBJc3RSMVpsNGdaeUw4QkxtaHJJbVlOREJaSnBMN1hYLzhoSXFyN2ZwKzlDVzdNak9iT2pwMXNEeUNRUGN4OTJ2UHVnUjBFYTFzczJkZkhDSTRycnAvT1BlTVo5MmM1RENvM1pOOEJ6KzE4eTdmbGdsaWJUd1Iyc0RLcFhBYnpCYUdqcVRIMzJrVkgyTWNmY3ptSXJra2dUY0EzbzF4cEMxTFVuRVZtWEZ2VVZzaDZBSUNKT0VlVGd4V0xRd255ZjJMYnE1d01KdjJvekduSFBnQWI0eWZaaXpPeitaMTlPWVhFMEVZc2p2RzJ6aDFRTWYwWVRiTmtaVkhnSGdSSkdMV1ExdGp5RWZEdEwrMkRSSUdyQmduTjUrYWlId0xXdVQrK1ZNTDN1OXZ5a1RKdHlhTWVrRWxuaWlZRTcwaUJiR2VYZGtza3E2MHBSdjhjaGdoT1JmVzFxdVV2NzI3cVpQekJCK3ordmlBMW41SFoybTdsNVpleXFJdm0vcG1laUZtc3AzcjhaRkh4VWxnNEJSYlJEZklxbjUza0grTWpLRVBVMGpDcnVmaFcrcUI5elRiM084bDB5T21yZ09KSHpJN2JTWWxHY0p4Mnl5ZUJucW1ra3RPVGlxQXdUakZkMkczSVoyL0hsdHE0TDltZ1pCMFZXL2NEdDdwZWdYZDBSUE0vRlQzMkViZUVSU3MzRzVDUnBNQlZEZkl0enpYeThBckFkK281UytJUGx0eHA5Tmt5NjNGRmI3UnRGM1p3RnpkcW5wOVBlODFTOHVOZXR4U05CMGNobWg1Z2dkU0w4YUhyZEdOajkyRklPY0dsNjgydU1zSEtTeWUrZlBnYlJSR25uangzMUpvYm5oMVVGaks4T2xTdk54d3kwNUk3bUZRejRjNDQ0RTQxSi9vU01nQWo4RmlVL1hrOUFORExIMHRubzIrMGRlZCIsIml2IjoiZWVhOTA4MzdlMzE1NGNjMCIsImtleUxhYmVsIjoiVGhlQ2x1Yl9RMSJ9";
		String result = new String(Base64.getDecoder().decode(result_e), StandardCharsets.UTF_8);
		System.out.println("44=:"+result);
//		String resultData = "xT1aOrKKpdfyXdOXB3pg+eyIe1Y3jcqlaYAIqrOdNKywWFkt+qZlcyCmTst8jcVce4GBGf5xvyiP6oXKiLmyCn8XHqOfJipo73A5nFuahwI0i5GJRvV+/KcbGbM3fxYKW+shIqJ9UDpwKei62w5a60DcPJNi83KpMNYX3Rfp7qpzcFRLkwrqKNLG9JJxipFbwcViOWBuM4BbDQ7PULENt6HuN8lHWD+1PxT4cE90lgSoUS9uRZNKC/ZRr8TkRnhYb33qB7O8Edeh4z098ERjnG5uSIASo5sWXDgxIgCyQCK3qNLfsHo0IpTeBhlFE0fuluDU3tdOm1wkq9kTm6WE+WWjIVlltb7Te/wnFigbnad9gebRYs8FHT3OK8BJnfpPafBEC5mYNpktPMlJQ0q8o2VKi6HqW+kxEMcLK9Pr2JJ5mnvudd4hLm2jhOD5TDlceC431Lt+7gfnT7hB+lCsR5ikDxSpYTD4lVLPubal50efHe6A97Qyz4v0Z52NMfzvjudKOoTQJC0ffNL8uwOHCaJf8YWixrdP3k4PymLE+jGKm1vK0gsc7fyT7QVommM0qMLElCdSykPO34k25e/hhLzE44Fg3mIrWhraefq8cG+imN9YFdys4TviwcF0M7Q2NI7JLfqsawUaAGKG1x4vc2vA/pMgR1zPvjOpawTMlR5yMuuPaEu64fezgK0nRFCdgrKQI1PQ/7ZAecKVdb9YfGWY8kUj7B5wZa4Vl3lXCyPAjCpHW+S/VzXlnmbuoGPtrBwFDQeDtSlE0xAPY/5NQ1MSgIdWQYaMdVsjCq0R4bQ1SeIzzrIgEpWP3QKHSYdOSz2ytxnUUYdQPVE3yIHPs7VOkx3TcAQpJL5bsNwyRUIVgE8pw7oCiiGS7hUIMdr+p5jn50v2VzDMZpfJUrRzrERFUD6NWv3eFOlEunoLWxyYYlnarh8RPj1S2asw1uuQnOlHlasvX5qc5HnLfaW4IepUaLSpSoYxBYU0l7JNTemtulAYA4ULCG8fPqAM7Fzr";
//		String resultData_d = decryptAES("9041bc0c94834846", resultData, "cc814895832b4eca");
		String resultData = "YBADmys4fxtnHl0GPojxEZ3OGejM2sDdwgEs8AILjQQLi5sPCVp4AoCMD6fyolBUd7Ddbppb0At55h4mOi6p3YLxUIbQhvZl2BlPp0nEPFe4kLGpAWJGkW8TJM5R/XV3EV9r6ZCGwxDEMLt4kLLUbePEPFMl+gHqR9lUc57olQNscFeZzLZ2WZf0viuiJedHuVK7G75DBLcybQnA2wBeLSovy2L80E2FIv40uoRXsK04YI+ElZtQ2UhqtdvB6twebnHTmEGbe8CM5E3SsKKiTXd9XYoCEG3/QyTefSo5lrX59dP5HHcEPFPIstR1Zl4gZyL8BLmhrImYNDBZJpL7XX/8hIqr7fp+9CW7MjObOjp1sDyCQPcx92vPugR0Ea1ss2dfHCI4rrp/OPeMZ92c5DCo3ZN8Bz+18y7flglibTwR2sDKpXAbzBaGjqTH32kVH2McfczmIrkkgTcA3o1xpC1LUnEVmXFvUVsh6AICJOEeTgxWLQwnyf2Lbq5wMJv2ozGnHPgAb4yfZizOz+Z19OYXE0EYsjvG2zh1QMf0YTbNkZVHgHgRJGLWQ1tjyEfDtL+2DRIGrBgnN5+aiHwLWuT++VML3u9vykTJtyaMekElniiYE70iBbGeXdkskq60pRv8chghORfW1quUv727qZPzBB+z+viA1n5HZ2m7l5ZeyqIvm/pmeiFmsp3r8ZFHxUlg4BRbRDfIqn53kH+MjKEPU0jCrufhW+qB9zTb3O8l0yOmrgOJHzI7bSYlGcJx2yyeBnqmkktOTiqAwTjFd2G3IZ2/Hltq4L9mgZB0VW/cDt7pegXd0RPM/FT32EbeERSs3G5CRpMBVDfItzzXy8ArAd+o5S+IPltxp9Nky63FFb7RtF3ZwFzdqnp9Pe81S8uNetxSNB0chmh5ggdSL8aHrdGNj92FIOcGl682uMsHKSye+fPgbRRGnnjx31Jobnh1UFjK8OlSvNxwy05I7mFQz4c444E41J/oSMgAj8FiU/Xk9ANDLH0tno2+0ded";
		String resultData_d = decryptAES("198eecfd0d154845", resultData, "eea90837e3154cc0");
		System.out.println("55=:"+resultData_d);
	}
}
