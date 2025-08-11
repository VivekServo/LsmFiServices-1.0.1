//package com.LsmFiServices.Utility;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileNotFoundException;
//import java.io.IOException;
//import java.util.Enumeration;
//import java.util.Properties;
//import java.util.StringTokenizer;
//
//import org.apache.log4j.LogManager;
//import org.apache.log4j.Logger;
//import org.apache.log4j.PropertyConfigurator;
//
//
//public class CustomLogger {
//
//	private static String logPath;
//	private static PropertyConfigurator propertyConfigurator;
//
//	static {
//		loadConfiguration(
//				System.getProperty("user.dir") + File.separator + "SRVConfig" + File.separator + "LSM_API.properties");
//	}
//
//	private static void loadConfiguration(String propPath) {
//		Properties props = new Properties();
//		FileInputStream fIn = null;
//		propertyConfigurator = null;
//		propertyConfigurator = new PropertyConfigurator();
//		try {
//			fIn = new FileInputStream(propPath);
//			props.load(fIn);
//
//			File file = null;
//			logPath = System.getProperty("user.dir") + File.separator + "SRVLogs" + File.separator
//					+ props.getProperty("ROOT_FILEPATH");
//			System.out.println("logPath>>" + logPath);
//			file = new File(logPath);
//			if (!file.exists()) {
//				file.mkdir();
//			}
//
//			props = loadProperties(props);
//
//		} catch (FileNotFoundException ioe) {
//
//			System.err.println("Please put your logger property file in product configuraton folder(\""
//					+ System.getProperty("user.dir") + File.separator + "SRVConfig\")");
//			ioe.printStackTrace();
//		} catch (NullPointerException ioe) {
//			ioe.printStackTrace();
//		} catch (IOException ex) {
//			ex.printStackTrace();
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		} finally {
//			try {
//				if (fIn != null) {
//					fIn.close();
//					fIn = null;
//				}
//			} catch (FileNotFoundException ioe) {
//				ioe.printStackTrace();
//			} catch (IOException ioe) {
//				ioe.printStackTrace();
//			}
//		}
//		System.out.println("This is outside of :::: " + props.getProperty("log4j.rootLogger"));
//		propertyConfigurator.doConfigure(props, LogManager.getLoggerRepository());
//		System.out.println("This is Configured Path : " + propPath.toString());
//	}
//
//	private static Properties loadProperties(Properties prop) throws Exception {
//		Properties props = prop;
//		StringTokenizer tokenizer = null;
//		Enumeration keys = null;
//		String key = "";
//		String value = "";
//		String token = "";
//
//		for (keys = props.keys(); keys.hasMoreElements();) {
//			key = ((String) keys.nextElement()).trim();
//			System.out.println("Property Key : " + key);
//			if (key.startsWith("log4j.logger.")) {
//				value = props.getProperty(key);
//				System.out.println("Property Value : " + value);
//				tokenizer = new StringTokenizer(value, ",");
//				while (tokenizer.hasMoreTokens()) {
//					token = tokenizer.nextToken();
//					System.out.println("Property Token : " + token);
//					key = "log4j.appender." + token.trim() + ".File";
//					value = props.getProperty(key);
//					if (value != null) {
//						props.setProperty(key, logPath + File.separator + value);
//					}
//				}
//				tokenizer = null;
//			}
//		}
//		return props;
//	}
//
//	private static Logger DEBUGLogger = Logger.getLogger("DEBUGLogger");
//	private static Logger ERRORLogger = Logger.getLogger("ERRORLogger");
//	private static Logger logger = Logger.getLogger("CONSOLELogger");
//
//	public static void writeDEBUGLogger(String sHeader, String message) {
//		DEBUGLogger.info("\n----------\n" + sHeader + "\n----------\n" + message);
//	}
//
//	public static void writeERRORLogger(Object input, Exception ex) {
//		StackTraceElement stackStrace = Thread.currentThread().getStackTrace()[2];
//		String className = stackStrace.getClassName();
//		String methodName = stackStrace.getMethodName();
//		String fileName = stackStrace.getFileName();
//		int lineNumber = stackStrace.getLineNumber();
//		String message = "\n\n\nCLASS NAME:    " + className + "\n\n" + "METHOD NAME:   " + methodName + "\n\n"
//				+ "FILE NAME:     " + fileName + "\n\n" + "LINE NUMBER:   " + lineNumber + "\n\n" + "INPUT DATA:    "
//				+ input + "\n\n\n\n\n";
//		ERRORLogger.error(message, ex);
//
//	}
//
//	public static void writeConsoleLogger(String input, String messages) {
//		StackTraceElement stackStrace = Thread.currentThread().getStackTrace()[2];
//		String className = stackStrace.getClassName();
//		String methodName = stackStrace.getMethodName();
//		String fileName = stackStrace.getFileName();
//		int lineNumber = stackStrace.getLineNumber();
//		String message = "\n\nCLASS NAME:    " + className + "\n\n" + "METHOD NAME:   " + methodName + "\n\n"
//				+ "FILE NAME:     " + fileName + "\n\n" + "LINE NUMBER:   " + lineNumber + "\n\n" + "Mesaages:   "
//				+ messages + "\n\n" + "INPUT DATA:    " + input + "\n\n\n\n\n";
//		logger.info(message);
//	}
//
//}
