package com.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.tuple.Pair;
import org.json.JSONObject;

import com.ots.TheClubEncryptUtil;
import com.ots.config;
import com.ots.piiEncrypter;

@WebServlet("/theclubEn")
public class theclubEn extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public theclubEn() {
		super();
		// TODO Auto-generated constructor stub
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub

		doPost(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		
		
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		

		// 从请求体中读取 JSON 数据
		StringBuilder jsonString = new StringBuilder();
		String line;
		try (BufferedReader reader = request.getReader()) {
			while ((line = reader.readLine()) != null) {
				jsonString.append(line);
			}
		}
		
		// 解析 JSON 字符串
		JSONObject theclub_data = new JSONObject(jsonString.toString());
//		System.out.println("theclub_data: " + theclub_data.toString());
		if (theclub_data == null) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 参数为空，返回 400 错误
			JSONObject errorResponse = new JSONObject();
			errorResponse.put("returncode", 400);
			errorResponse.put("message", "theclub_data header is required");
			response.getWriter().write(errorResponse.toString());
			return; // 退出，不再向下执行
		}
	
		//设置header:
		String theclub_txt = request.getHeader("theclub_txt");
		String Content_Type = request.getHeader("Content_Type");
		if (theclub_txt == null || theclub_txt.isEmpty() || Content_Type == null || Content_Type.isEmpty()) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 参数为空，返回 400 错误
			JSONObject errorResponse = new JSONObject();
			errorResponse.put("returncode", 400);
			errorResponse.put("message", "theclub_txt header is required");
			response.getWriter().write(errorResponse.toString());
			return; // 退出，不再向下执行
		}
//		System.out.println("theclub_txt: " + theclub_txt);
		
		// 检查必要字段是否为空
		JSONObject jsonResponse = new JSONObject();
		try {
			// 你可以继续进行加密和其他操作
			TheClubEncryptUtil theclubEn = new TheClubEncryptUtil();
			config cf = new config();
			piiEncrypter pii = new piiEncrypter();
			String iv = pii.nextRandomIV();

			// 获取秘钥
			Pair<String, String> result = cf.getKey();
//			System.out.println("result:="+result);
			String theclub_label = result.getLeft();
//			System.out.println("theclub_label:="+theclub_label);
//			String theclub_value = result.getRight();
//			System.out.println("theclub_value:="+theclub_value);
			
			
			
			
			// 获取并加密数据
			Map<String, String> apikeylabel = config.parseCIMString(theclub_txt); 
//			System.out.println("apikeylabel:="+apikeylabel);
			// 假设使用密码加密
			String apikey = apikeylabel.get(theclub_label);
//			System.out.println("apikey:="+apikey);
			String data_e = theclubEn.encryptAES(apikey, theclub_data.toString(), iv);

			// 构造返回结果
			jsonResponse.put("encrypt", data_e);
			jsonResponse.put("iv", iv);
			jsonResponse.put("theclub_label", theclub_label);

			response.getWriter().write(jsonResponse.toString());
		} catch (Exception e) {
			e.printStackTrace();
			jsonResponse.put("returncode", 111); // 服务器内部错误
			response.getWriter().write(jsonResponse.toString());
		}
	}
}
