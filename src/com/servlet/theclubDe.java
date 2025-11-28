package com.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import com.ots.TheClubEncryptUtil;
import com.ots.config;

@WebServlet("/theclubDe")
public class theclubDe extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public theclubDe() {
		super();
		// TODO Auto-generated constructor stub
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
//		System.out.println("Request URL: " + request.getRequestURL());
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		String theclub_data = request.getParameter("theclub_data");
		String theclub_txt = request.getParameter("theclub_txt");
		String theclub_label = request.getParameter("TheClub_label");
		// String theclub_iv = request.getParameter("TheClub_iv");

		JSONObject jsonResponse = new JSONObject();
		if (theclub_data == null || theclub_data.isEmpty() || theclub_label == null || theclub_label.isEmpty()
				|| theclub_txt == null || theclub_txt.isEmpty()) {
//			response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 参数为空，返回 400 错误
			jsonResponse.put("returncode", 400);
			jsonResponse.put("message", "theclub_data header is required");
			response.getWriter().write(jsonResponse.toString());
			return; // 返回后不再执行后续逻辑
		}

		TheClubEncryptUtil theclubde = new TheClubEncryptUtil();
		

		try {
			
			// 解密theclub_data:{data,keyLabel,iv}
			String result = new String(Base64.getDecoder().decode(theclub_data), StandardCharsets.UTF_8);
//			System.out.println("44=:" + result);

			JSONObject result_data = new JSONObject(result);
			String data = result_data.getString("data");
			String iv = result_data.getString("iv");
			String keyLabel = result_data.getString("keyLabel");
//			System.out.println("data=:" + data);
//			System.out.println("keyLabel=:" + keyLabel);

			// String theclub =
			// "TheClub_Q1:198eecfd0d154845,TheClub_Q2:04cfa235944241fd,TheClub_Q3:bbee5a562810437d,TheClub_Q4:9041bc0c94834846";
			Map<String, String> apikey = config.parseCIMString(theclub_txt);
//			System.out.println("apikey:" + apikey);
			// String keylabel = apikey.get("TheClub_Q1");
			String keylabel = apikey.get(theclub_label);
//			System.out.println("keylabel:" + keylabel);

			// "198eecfd0d154845", resultData, "eea90837e3154cc0"
			String theclub_decrypt = theclubde.decryptAES(keylabel, data, iv);
//			System.out.println("55=:" + theclub_decrypt);

			JSONObject result_dedata = new JSONObject(theclub_decrypt);
//			System.out.println("keyLabel=:" + result_dedata);
			// 出参
			// JSONObject jsonResponse = new JSONObject();

			jsonResponse.put("result", result_data);
			jsonResponse.put("result_decrypt", result_dedata);

			response.setContentType("application/json");
			response.getWriter().write(jsonResponse.toString());

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			// response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			int returncode = 111;
			jsonResponse.put("returncode", returncode);

		}
	}

}
