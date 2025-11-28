package com.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import com.db.CryptoUtility;

public class UtilConnection {


	public static Connection getConnection() throws SQLException{


		// 加载配置文件
		Properties properties = new Properties();
		FileInputStream file = null;
		try {
			file = new FileInputStream("src/config.properties");
		} catch (FileNotFoundException e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
		}
		try {
			properties.load(file);
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		// 获取配置信息
		String driver = properties.getProperty("driver");
		String url = properties.getProperty("url");
		String username = properties.getProperty("username");
		String password = properties.getProperty("password");
		String decryptpass = CryptoUtility.decrypt(password, "JL>6UbUWYe(b;}i0ku1fCSo+UO==kzA^", "M`8`O>Cm8aVg`YIH",
				"|[FYfEN5)Ow285xD");
		
		
		Connection connection = null;
		try {
			Class.forName(driver);
			// System.out.println("加载成功");

//			connection = DriverManager.getConnection(url, username, CryptoUtility.decrypt(password, "JL>6UbUWYe(b;}i0ku1fCSo+UO==kzA^", "M`8`O>Cm8aVg`YIH",
//					"|[FYfEN5)Ow285xD"));
			connection = DriverManager.getConnection(url, username, decryptpass);
			System.out.println("连接成功");
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();	
			System.out.println("驱动或连接失败！");
		}
		return connection;

	}
}
