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

@WebServlet("/encrypt")
public class encrypt extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public encrypt() {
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
		String key_label = request.getParameter("key_label");
		//String action = request.getParameter("action");  //encrypt   decrypt
		piiEncrypter pii = new piiEncrypter();
		JSONObject jsonResponse = new JSONObject();
		String iv = null;
		
		if(flowNum ==null || key_label ==null ) {
	        int returncode = 400;  // 请求参数错误
            jsonResponse.put("returncode", returncode);
            response.getWriter().write(jsonResponse.toString());
            return; // 返回后不再执行后续逻辑
		}
		
		try {
			// 随机的IV
			iv = pii.nextRandomIV();
			System.out.println("iv:" + iv);

			// 获取秘钥
			// 季度
			config config = new config();
			LocalDate currentDate = LocalDate.now();
			int currentMonth = currentDate.getMonthValue();
			System.out.println("currentMonth:" + currentMonth);
			String keylabel = config.getQuarter(currentMonth);
			System.out.println("key_label:" + keylabel);

//			Map<String, String> apikeylabel = config.extractKeyLabels(key_label);
			Map<String, String> apikeylabel = config.parseCIMString(key_label);
			String apikey = apikeylabel.get(keylabel);
			System.out.println("apikey:" + apikey);

			// 加密
			encryption en = new encryption();
		    String encrypt = en.encryptAes(flowNum, apikey, iv);
			System.out.println("encrypt:" + encrypt);
			
			// 出参
//			JSONObject jsonResponse = new JSONObject();
		    if(encrypt != null) {
		    	jsonResponse.put("encrypt", encrypt);
				jsonResponse.put("iv", iv);
				jsonResponse.put("key_label", keylabel);
			}else {
				int returncode = 111;
				jsonResponse.put("returncode", returncode);
			}
		    
			response.setContentType("application/json");
			response.getWriter().write(jsonResponse.toString());

		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		 String de_flowNum = request.getParameter("deflowNum");
	
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);

	}

}
