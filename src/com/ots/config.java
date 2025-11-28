package com.ots;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.tuple.Pair;

public class config {
	
    private static String TheClub_Q1 = "198eecfd0d154845";
    private static String TheClub_Q2 = "04cfa235944241fd";
    private static String TheClub_Q3 = "bbee5a562810437d";
    private static String TheClub_Q4 = "9041bc0c94834846";
	
	//获取季度
	public String getQuarter(int month) {
		String quarter = null;
		switch (month) {
		case 1:
		case 2:
		case 3:
			return quarter = "CIM_Q1";
		case 4:
		case 5:
		case 6:
			return quarter = "CIM_Q2";
		case 7:
		case 8:
		case 9:
			return quarter = "CIM_Q3";
		case 10:
		case 11:
		case 12:
			return quarter = "CIM_Q4";
		}
		return quarter;

	}
    public static Pair<String, String> getKey() {
        // get quarter number of the year
        int quarter = (int) Math.ceil((double) java.time.LocalDate.now().getMonthValue() / 3);
        switch (quarter) {
            case 1:
                return Pair.of("TheClub_Q1", TheClub_Q1);
            case 2:
                return Pair.of("TheClub_Q2", TheClub_Q2);
            case 3:
                return Pair.of("TheClub_Q3", TheClub_Q3);
            case 4:
                return Pair.of("TheClub_Q4", TheClub_Q4);
            default:
                return Pair.of("TheClub_Q1", TheClub_Q1);
        }
    }
	
	// 提取 key_lable 和对应的值
	  public static Map<String, String> parseCIMString(String key_label) {
	        Map<String, String> cimMap = new HashMap<>();
	        // 分割成键值对
	        String[] pairs = key_label.split(",");
	        for (String pair : pairs) {
	            // 获取键和值
	            String[] keyValue = pair.split(":", 2);
	            if (keyValue.length == 2) {
	                String key = keyValue[0];
	                String value = keyValue[1];
	                cimMap.put(key, value);
	            }
	        }
	        return cimMap;
	    }
	  
	  
	  
	
	// 提取 key_lable 和对应的值
	 public static Map<String, String> extractKeyLabels(String input) {
	        Map<String, String> keyLabelMap = new HashMap<>();

	        // 使用正则表达式匹配 CIM_Q1, CIM_Q2 等键值对，忽略大小写
//	        String regex = "(CIM_Q[1-4]):([\\w]+)";
	        String regex = "CIM_Q([1-4]):([A-Za-z0-9+/=]+)";
	        
	        // 编译正则表达式并初始化匹配器
	        Pattern pattern = Pattern.compile(regex);
	        Matcher matcher = pattern.matcher(input);

	        // 遍历匹配到的结果
	        while (matcher.find()) {
	            String keyLabel = matcher.group(1);  // CIM_Q1, CIM_Q2, CIM_Q3, CIM_Q4
	            String value = matcher.group(2);     // 对应的加密值，如 12345,

	            // 将匹配到的 keyLabel 和 value 存入 map
	            keyLabelMap.put(keyLabel, value);
	        }

	        return keyLabelMap;
	    }

}
