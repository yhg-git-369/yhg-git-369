package com.servlet;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.Map;

import javax.crypto.NoSuchPaddingException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import com.ots.config;
import com.ots.decryption;
import com.ots.encryption;
import com.ots.piiEncrypter;

@WebServlet("/decrypt")
public class decrypt extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public decrypt() {
		super();
		// TODO Auto-generated constructor stub
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		// 响应请求：json
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		// 请求参数
		String flowNum = request.getParameter("flowNum");
		String key_num = request.getParameter("key_num");
		String key_label = request.getParameter("key_label");
		String iv = request.getParameter("iv"); // 解密的iv
		piiEncrypter pii = new piiEncrypter();
		JSONObject jsonResponse = new JSONObject();
		
		if(flowNum ==null || key_num ==null || key_label == null || iv == null) {
	        int returncode = 400;  // 请求参数错误
            jsonResponse.put("returncode", returncode);
            response.getWriter().write(jsonResponse.toString());
            return; // 返回后不再执行后续逻辑
		}
		// 获取秘钥
		// // 季度
		// config config = new config();
		// LocalDate currentDate = LocalDate.now();
		// int currentMonth = currentDate.getMonthValue();
		// String quarter = config.getQuarter(currentMonth);
		// //System.out.println("key_label:" + quarter);

//		String label = "CIM_Q1:DmEf94/lDPXhFW2eg4ZTJYPY2DGbQl7uAu7M9cMY1Q0=,CIM_Q2:3DYu/Ib5xbMYPONUNYcEJgddJ8HTGkRW8vTw0WmmAmM=,CIM_Q3:UceFw0jHQRQd1SC22gh3M5abfncxnpoLy0A3ZpHKAfU=,CIM_Q4:j/Qg93cm9ym+eVWHTsEjm5CvELfySUP9WyIMX+m1Y2E=";
		Map<String, String> apikey = config.parseCIMString(key_label);
		System.out.println("apikey:" + apikey);
		String keylabel = apikey.get(key_num);
		System.out.println("apikey:" + keylabel);

		// 解密
		decryption de = new decryption();
		String decrypt = de.decryptAes(flowNum, keylabel, iv);
		 System.out.println("decrypt:"+decrypt);

		// 出参
//		JSONObject jsonResponse = new JSONObject();
		if(decrypt != null) {
			jsonResponse.put("decrypt", decrypt);
		}else {
			int returncode = 111;
			jsonResponse.put("returncode", returncode);
		}
		

		response.setContentType("application/json");
		response.getWriter().write(jsonResponse.toString());

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
