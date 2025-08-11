package com.svt.controllers;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.apache.commons.io.IOUtils;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.svt.utils.common.OperationUtillity;
import com.svt.utils.dataConnectivity.dbConnection;

//  @author ban374499

@RestController
@RequestMapping("svt")
public class MISUploadController {

	private static final Logger logger = LoggerFactory.getLogger(MISUploadController.class);
	static String misFileName = "";

	@GetMapping("/uploadSVTMIS")
	public String misUploadSVT() throws IOException, ParseException {

		String FinalResult = "";
		logger.info("MISUploadController.misUploadSVT()-> [File reading started!...]");
       try {
		String inputDir = System.getProperty("user.dir") + File.separator + "Process" + File.separator + "DAILY_MIS_FILE";
//		String inputDir = "C:\\Users\\Servosys\\Desktop\\Source\\DAILY_MIS_REPORT";
		String archivePath = inputDir + File.separator + "PROCESSED_FILE";

		List<String[]> records = readFile(inputDir,archivePath);
		// Process and store data into the database
		logger.info("MISUploadController.misUploadSVT()-> [File reading done!... now saving data...] ");
		if (!records.isEmpty() && records.get(0) != null && records.get(0).length > 0) {
			if (records.get(0)[0].contains("already Processed")) {
                   return records.get(0)[0];
			}
		}
		try {
			FinalResult = storeDataIntoDatabase(records, misFileName);
		} catch (Exception e1) {
			logger.info("MISUploadController -> Error Occurred while data storing --> [ "+ OperationUtillity.traceException("Error while storing data  ", e1) + "]");
		}
		
		logger.info("MISUploadController.misUploadSVT()-> [File reading done!] Data Storing Completed ");

		if ("OK".equalsIgnoreCase(FinalResult)) {
			Path sourcePath = Paths.get(inputDir + File.separator + misFileName);
			Path targetpath = Paths.get(archivePath);
//			 Path sourcePath = Paths.get("C:\\Azhar's Workspace\\Source\\DAILY_MIS_REPORT_28032025.txt");
//		      Path targetpath = Paths.get("C:\\Azhar's Workspace\\Source\\Destination");
			logger.info("MISUploadController -> targetpath " + targetpath);

			if (!Files.exists(targetpath)) {
				Files.createDirectories(targetpath); // Creates nested folders if needed
				logger.info("MISUploadController -> Output Directory Created " + sourcePath);
			}
      
			Path targetPath = targetpath.resolve(sourcePath.getFileName());
			try {
				Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				logger.info("MISUploadController -> File Movement Failed --> [ "
						+ OperationUtillity.traceException("Failure while readFile  ", e) + "]");
			}
		} else {
			FinalResult = "MIS FILE UPLOAD FAILED";
		}
        } catch (Exception e1) {
			logger.info("MISUploadController -> Error Occurred while data storing --> [ "+ OperationUtillity.traceException("Error while storing data  ", e1) + "]");
		}
		logger.info("MISUploadController.misUploadSVT()-> [File Upload Completed Successfully!!!]  = Final Result " + FinalResult);
		return FinalResult;
	}

	public static List<String[]> readFile(String inputDir,String archivePath) throws IOException {
		List<String[]> records = new ArrayList<>();
		String[] str = {};
		File dir = new File(inputDir);

		Path sourcePath = Paths.get(inputDir);

		if (!Files.exists(sourcePath)) {
			Files.createDirectories(sourcePath); 
			logger.info("MISUploadController -> Directory Created " + sourcePath);
		}

		if (dir.exists() && dir.isDirectory()) {
			File[] files = dir.listFiles();

			for (File file : files) {
				misFileName = file.getName();
				logger.info("MISUploadController -> dir file name  " + inputDir+ File.separator +misFileName);
               if(checkFileAlreadyProcessed(misFileName)) {
            	   str[0] = "File ["+misFileName + "] is already Processed";
            	   records.add(str);
            	   return records;
               } else {
            	 if(!("PROCESSED_FILE".equalsIgnoreCase(misFileName))) {
            		 File arcFile = new File(archivePath);
            			File[] existingFile = arcFile.listFiles();
            			if(existingFile!= null) {
            				for (File f : existingFile) {
            					if(f.isFile()) {
            						if(!f.delete()) {
            							   str[0] = "Failed to delete existing file";
            			            	   records.add(str);
            			            	   return records;
            						}
            					}
            				}
            			}
				try (ZipInputStream zis = new ZipInputStream(new FileInputStream(inputDir+ File.separator +misFileName))) {
					 ZipEntry entry;
					 while ((entry = zis.getNextEntry()) != null) {
                   logger.info("MISUploadController -> file name  " + entry.getName());
					 if (!entry.isDirectory() && entry.getName() != null && entry.getName().endsWith(".txt")) {
					BufferedReader br = new BufferedReader(new InputStreamReader(zis));
						String line;
						while ((line = br.readLine()) != null) {
							// logger.info("MISUploadController -> line "+line);
							String[] record = line.split("\\|");
							String[] fixedArray = new String[35];
							for (int i = 0; i < 35; i++) {
								fixedArray[i] = (i < record.length) ? record[i].trim() : ""; 
							}
							records.add(fixedArray);
					}
				}
		    } 
			 zis.closeEntry();		
			} // 
           }
          }
		 }
		}
		return records;
	}

	public static String storeDataIntoDatabase(List<String[]> records, String MISFileName) throws ParseException, Exception {
		logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase() List of Records ");
		String result = "";
		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

		try (Connection con = dbConnection.getConnection()) {
			// Disable auto-commit to use batch processing
			logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase().con " + con);
			
			con.setAutoCommit(false);
			
			try (PreparedStatement inspstmt = con.prepareStatement("INSERT INTO  SVT_DELINK_MS_HIST SELECT * FROM SVT_DELINK_MS")) {
				   int i = inspstmt.executeUpdate();
				   logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase().rows archived " + i);
			    }
			
			try (PreparedStatement pstmt1 = con.prepareStatement("DELETE FROM SVT_DELINK_MS")) {
				   int i = pstmt1.executeUpdate();
				   logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase() Delink ms cleared " + i);
			    }
					
			String sql = "INSERT INTO SVT_DELINK_MS (CUST_ID, NAME, CUST_CONST, PARENT_LIMIT_PREFIX_SUFFIX  , PARENT_LIMIT, "
					+ "CHILDLIMITID, LIMIT_DESC, SANCT_LIM, LIMIT_CREATED_TIME, LIM_SANCT_DATE, LIM_EXP_DATE, LIMIT_CRNCY_CODE, "
					+ "TOT_LIAB, NON_FUND, FUND, SEC_TYPE, SEC_CODE, SECDESC, SEC_CRNCY, SEC_LODGE, SEC_REVIEW, SEC_CEILING, "
					+ "SEC_VAL, SEC_SRL_NUM, COLLATERAL_CLASS, COLLATERAL_CLASS_DESCRIPTION, NATURE_OF_CHARGES, NATURE_OF_CHARGE_DESC, "
					+ "DUE_DATE, FROM_DERIVED_VALUE, LIC_POLICY_NUMBER, LIC_POLICY_AMOUNT, FD_NUMBER, APPROVAL_LEVEL, LAST_VALUATION_DATE,MIS_FILENAME) "
					+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?)";

			try (PreparedStatement pstmt = con.prepareStatement(sql)) {
				int batchSize = 1000; // Batch size for batch insert, you can adjust this
				int[] rowsaffected;
				int count = 0;
				for (String[] record : records) {
//                	logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase().record " + record[32] );
					if (count > 0) {
						pstmt.setString(1, record[0]); // CUST_ID
						pstmt.setString(2, record[1]); // NAME
						pstmt.setString(3, record[2]); // CUST_CONST
						pstmt.setString(4, record[3]); // PARENT_LIMIT_PREFIX_LIMIT_SUFFIX
						pstmt.setString(5, record[4]); // PARENT_LIMIT
						pstmt.setString(6, record[5]); // CHILDLIMITID
						pstmt.setString(7, record[6]); // LIMIT_DESC
						pstmt.setString(8, record[7]); // SANCT_LIM
						// pstmt.setDate(9, java.sql.Date.valueOf(record[8])); // LIMIT_CREATED_TIME
						if (!record[8].isEmpty() && "".equalsIgnoreCase(record[8])) {
							pstmt.setDate(9, new java.sql.Date((sdf.parse(record[8])).getTime())); // LIMIT_CREATED_TIME
						} else {
							pstmt.setDate(9, null); // LIMIT_CREATED_TIME
						}
						if (!record[9].isEmpty() && "".equalsIgnoreCase(record[9])) {
							pstmt.setDate(10, new java.sql.Date((sdf.parse(record[9])).getTime())); // LIM_SANCT_DATE
						} else {
							pstmt.setDate(10, null); // LIMIT_CREATED_TIME
						}
						if (!record[10].isEmpty() && "".equalsIgnoreCase(record[10])) {
							pstmt.setDate(11, new java.sql.Date((sdf.parse(record[10])).getTime())); // LIM_EXP_DATE
						} else {
							pstmt.setDate(11, null); // LIMIT_CREATED_TIME
						}
						pstmt.setString(12, record[11]); // LIMIT_CRNCY_CODE
						pstmt.setString(13, record[12]); // TOT_LIAB
						pstmt.setString(14, record[13]); // NON_FUND
						pstmt.setString(15, record[14]); // FUND
						pstmt.setString(16, record[15]); // SEC_TYPE
						pstmt.setString(17, record[16]); // SEC_CODE
						pstmt.setString(18, record[17]); // SECDESC
						pstmt.setString(19, record[18]); // SEC_CRNCY
						pstmt.setString(20, record[19]); // SEC_LODGE
						pstmt.setString(21, record[20]); // SEC_REVIEW
						pstmt.setString(22, record[21]); // SEC_CEILING
						pstmt.setString(23, record[22]); // SEC_VAL
						pstmt.setString(24, record[23]); // SEC_SRL_NUM
						pstmt.setString(25, record[24]); // COLLATERAL_CLASS
						pstmt.setString(26, record[25]); // COLLATERAL_CLASS_DESC
						pstmt.setString(27, record[26]); // NATURE_OF_CHARGES
						pstmt.setString(28, record[27]); // NATURE_OF_CHARGE_DESC
						if (!record[28].isEmpty() && "".equalsIgnoreCase(record[28])) {
							pstmt.setDate(29, new java.sql.Date((sdf.parse(record[28])).getTime())); // DUE_DATE
						} else {
							pstmt.setDate(29, null); // LIMIT_CREATED_TIME
						}
						pstmt.setString(30, record[29]); // FROM_DERIVED_VALUE
						pstmt.setString(31, record[30]); // LIC_POLICY_NUMBER
						pstmt.setString(32, record[31]); // LIC_POLICY_AMOUNT
						pstmt.setString(33, record[32]); // FD_NUMBER
						pstmt.setString(34, record[33]); // APPROVAL_LEVEL
						if (!record[34].isEmpty() && "".equalsIgnoreCase(record[34])) {
							pstmt.setDate(35, new java.sql.Date((sdf.parse(record[34])).getTime())); // LAST_VALUATION_DATE
						} else {
							pstmt.setDate(35, null); // LIMIT_CREATED_TIME
						}
						pstmt.setString(36, MISFileName); // INS_DATETIME
						pstmt.addBatch();
					}
					// Execute batch after every batchSize records
					if (++count % batchSize == 0) {
						rowsaffected = pstmt.executeBatch();
					}
				}
				        rowsaffected =  pstmt.executeBatch(); 	// Execute the remaining batch
				       // Commit the transaction
                        if(rowsaffected.length > 0) {
            			try (PreparedStatement inspstmt = con.prepareStatement("DELETE FROM  SVT_DELINK_MS_HIST WHERE TRUNC(INS_DATETIME) LIKE (SYSDATE-2)")) {
         				   int i = inspstmt.executeUpdate();
         				   logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase().rows removed " + i);
         			    }
                     }
				con.commit();
				result = "OK";
				logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase() ===> [Data inserted successfully!] ");
			} catch (SQLException e) {
				logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase() catch exception inner "+ OperationUtillity.traceException("1 -> ", e));
				con.rollback(); // Rollback on error
				result = e.getMessage();
			}
		} catch (SQLException e) {
			logger.info("MISUploadController.misUploadSVT().storeDataIntoDatabase() exception "+ OperationUtillity.traceException("2 -> ", e));
		}
		return result;
	}
	
	public static boolean checkFileAlreadyProcessed(String MISFileName)  {
		logger.info("MISUploadController.misUploadSVT().checkFileAlreadyProcessed().MISFileName "+MISFileName);
		boolean mis_flag = false;
        int count_mis =0;
		try (Connection con = dbConnection.getConnection()) {
			try (PreparedStatement pstmt = con.prepareStatement("SELECT COUNT(1) AS CNT_MIS FROM SVT_DELINK_MS WHERE MIS_FILENAME = ?")) {
				pstmt.setString(1, MISFileName);
				 try (ResultSet rs1 = pstmt.executeQuery()) {
						while (rs1.next()) {
							count_mis  = rs1.getInt("CNT_MIS");
						}
				 }
			}
		} catch (SQLException e) {
			logger.info("MISUploadController.misUploadSVT().checkFileAlreadyProcessed().exception "+ OperationUtillity.traceException("3 -> ", e));
		}
		if(count_mis >  0) {
			mis_flag = true;
		}  
		return mis_flag;
	}

}
