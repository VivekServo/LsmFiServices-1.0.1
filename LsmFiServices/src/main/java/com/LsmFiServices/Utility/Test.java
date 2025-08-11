package com.LsmFiServices.Utility;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Properties;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringEscapeUtils;
import org.springframework.stereotype.Service;

public class Test {

    public static boolean isZero(String value) {
	// Remove leading zeros and ensure proper comparison
	// Use BigDecimal to handle the string as a number with proper precision
	BigDecimal normalizedValue = new BigDecimal(value).stripTrailingZeros();
	return normalizedValue.compareTo(BigDecimal.ZERO) == 0;
    }

    public static void main(String[] args) {
    	Double d = 234.24;
		Double value = d * 1000000;
		System.out.println(value);
		DecimalFormat df = new DecimalFormat("0.###");
		String a = df.format(value);

    	System.out.println("Aaaa::"+a);
    	
    	
    	String response = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\"><soapenv:Header/><soapenv:Body><web:executeService><arg_0_0><![CDATA[<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:schemaLocation=\"http://www.finacle.com/fixml updateCorpCustomer.xsd\">        <Header>            <RequestHeader>                <MessageKey>                    <RequestUUID>CLS_1712202419541124</RequestUUID>                    <ServiceRequestId>executeFinacleScript</ServiceRequestId>                    <ServiceRequestVersion>10.2</ServiceRequestVersion>                    <ChannelId>CLS</ChannelId>                    <LanguageId></LanguageId>                </MessageKey>                <RequestMessageInfo>                    <BankId>BM3</BankId>                    <TimeZone></TimeZone>                    <EntityId></EntityId>                    <EntityType></EntityType>                    <ArmCorrelationId></ArmCorrelationId>                    <MessageDateTime>2024-12-17T19:05:41.124</MessageDateTime>                </RequestMessageInfo>                <Security>                    <Token>                        <PasswordToken>                            <UserId></UserId>                            <Password></Password>                        </PasswordToken>                    </Token>                    <FICertToken></FICertToken>                    <RealUserLoginSessionId></RealUserLoginSessionId>                    <RealUser></RealUser>                    <RealUserPwd></RealUserPwd>                    <SSOTransferToken></SSOTransferToken>                   </Security>            </RequestHeader>        </Header>        <Body>            <executeFinacleScriptRequest>            <executeFinacleScriptInputVO>             <requestId>FI_cmn_demogUpdate.scr</requestId>            </executeFinacleScriptInputVO>            <executeFinacleScript_CustomData>                <Customer_Id>583955557</Customer_Id>                <Status_Code>SOCL3</Status_Code>                <constCode>E3</constCode>                <Channel_Id>CLS<user_id></user_id></Channel_Id>            </executeFinacleScript_CustomData>            </executeFinacleScriptRequest>        </Body>    </FIXML>]]></arg_0_0></web:executeService></soapenv:Body></soapenv:Envelope>";
		try {
			if (response.contains("<RequestUUID>")) {
				String requestUUID = response.substring(
						response.indexOf("<RequestUUID>") + "<RequestUUID>".length(),
						response.indexOf("</RequestUUID>"));
				System.out.println("requestUUID --- >" + requestUUID);
			}
		} catch (Exception e) {
		}
    	
	System.out.println(isZero("0000000010000000000000.000000000000000000010"));
	
    System.out.println(commonUtility.isZero("30.00"));

	Map<String,String> hh =new HashMap<>();
	hh.put("ghfdjsak","ehyrfwjqdk");
	Map<String,Map<String,String>> ui = new HashMap<>();
	ui.put("Bharat",hh);
	System.out.println(ui);
	System.out.println(String.valueOf(ui));

//	System.out.println(Integer.parseInt("0.00"));
	String securityProviderName = "Security (3)";
	System.out.println(securityProviderName.split(" ")[1].replaceAll("[()]", "").trim());
	String customFormatedDate = "2024-12-12";
	DateTimeFormatter inputformater = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	DateTimeFormatter outputformater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	LocalDate date = LocalDate.parse(customFormatedDate, inputformater);
	customFormatedDate = date.format(outputformater);
	System.out.println("Date Checkl--->" + customFormatedDate);
    }

    public static void status(String a, String b, Map<String, String> map) {
	System.out.println(a);
	System.out.println(b);
	System.out.println(map);
    }

    public static String getStatus(String response) {

	String hostTransaction = "";
	String status = "";
	if (response.contains("<HostTransaction>")) {
	    hostTransaction = response.substring(response.indexOf("<HostTransaction>") + "<HostTransaction>".length(),
		    response.indexOf("</HostTransaction>"));
	    if (hostTransaction.contains("<Status>")) {
		status = hostTransaction.substring(hostTransaction.indexOf("<Status>") + "<Status>".length(),
			hostTransaction.indexOf("</Status>"));
	    }

	}
	return status;
    }

    public static String systemDateInCustomFormat() {
	String customFormatedDate = "";
//	LocalDate date = LocalDate.now();
	DateTimeFormatter formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	System.out.println("hsjka   ::m  " + LocalDate.now().format(formater));
//	System.out.println("Date Checkllllll--->" + customFormatedDate);
	return customFormatedDate; // dd-MM-yyyy

    }

    public static void mhjkain(String[] args) {
	System.out.println("bherfic" + LocalDate.now());

	String amount = "50.00";
	amount = Optional.ofNullable(amount).orElse("0.00");
	if (Float.parseFloat(amount) != 0.00) {
	    System.out.println(Float.parseFloat(amount));
	    System.out.println("in fif");
	}

	systemDateInCustomFormat();
	String securityProviderName = "Security (3)";
	String s11 = securityProviderName.split(" ")[1].replaceAll("[()]", "").trim();
	System.out.println(s11);

	String s4 = "ghfdjs";
	System.out.println(s4.replaceAll("\\[|\\]", ""));

	String g = "hello";
	int d = 0;
	int h = 0;
	List<Character> owels = Arrays.asList('a', 'e', 'i', 'o', 'u');
	for (char c : g.toCharArray()) {
	    if (owels.contains(c)) {
		d = g.indexOf(c);
	    }
	}

	String ff = "<?xml version='1.0' encoding='UTF-8'?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><ns0:executeServiceResponse xmlns:ns0=\"http://webservice.fiusb.ci.infosys.com\"><executeServiceReturn xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\"><FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\" xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\r\n"
		+ "<Header>\r\n" + "<ResponseHeader>\r\n" + "<RequestMessageKey>\r\n" + "<GlobalUUID/>\r\n"
		+ "<RequestUUID>CLS_1102024131329877</RequestUUID>\r\n"
		+ "<ServiceRequestId>executeFinacleScript</ServiceRequestId>\r\n"
		+ "<ServiceId>executeFinacleScript</ServiceId>\r\n"
		+ "<ServiceRequestVersion>10.2</ServiceRequestVersion>\r\n"
		+ "<ServiceVersion>10.2</ServiceVersion>\r\n" + "<ChannelId>CLS</ChannelId>\r\n"
		+ "<OriginatorId>CLS</OriginatorId>\r\n" + "<OriginatorInstanceId/>\r\n" + "<OriginatorVersion/>\r\n"
		+ "<LanguageId>en_US</LanguageId>\r\n" + "</RequestMessageKey>\r\n" + "<ResponseMessageInfo>\r\n"
		+ "<BankId>BM3</BankId>\r\n" + "<TimeZone>GMT+05:30</TimeZone>\r\n"
		+ "<MessageDateTime>2024-10-01T13:13:30.534</MessageDateTime>\r\n" + "</ResponseMessageInfo>\r\n"
		+ "<UBUSTransaction>\r\n" + "<Id>null</Id>\r\n" + "<Status>FAILED</Status>\r\n"
		+ "</UBUSTransaction>\r\n" + "<HostTransaction>\r\n" + "<Id>E0000</Id>\r\n"
		+ "<Status>FAILURE</Status>\r\n" + "</HostTransaction>\r\n" + "<HostParentTransaction>\r\n"
		+ "<Id>null</Id>\r\n" + "<Status>null</Status>\r\n" + "</HostParentTransaction>\r\n"
		+ "<CustomInfo/>\r\n" + "</ResponseHeader>\r\n" + "</Header>\r\n" + "<Body>\r\n" + "<Error>\r\n"
		+ "<FIBusinessException>\r\n"
		+ "<ErrorDetail><ErrorCode>W0205</ErrorCode><ErrorDesc>Transactions exist for the account in entered status.</ErrorDesc><ErrorSource></ErrorSource><ErrorType>BE</ErrorType></ErrorDetail>\r\n"
		+ "</FIBusinessException>\r\n" + "</Error></Body>\r\n" + "</FIXML>\r\n"
		+ "</executeServiceReturn></ns0:executeServiceResponse></S:Body></S:Envelope>";

	String statuc = getStatus(ff);
	System.out.println(" getStatus(ff) :: " + getStatus(ff).trim());

	String requesttype = "STATUS CODE UPDATION :: ACCOUNT NUMBER :: 47382,STATUS CODE :: hskjaeuwi";
	String accountNum = requesttype.split("::")[2].split(",")[0].trim();
	System.out.println(accountNum);

	Map<String, Map<String, String>> respMap = new HashMap<>();

	Map<String, String> inner = new HashMap<>();
	inner.put("dhb", "badk.fb");
	inner.put("bkidf", "naosb");
	inner.put("hwierfh", "msdkvfb");
	respMap.put(inner.get("dhb"), inner);

	Map<String, String> inner1 = new HashMap<>();
	inner1.put("jksdf", "jnscknfb");
	inner1.put("bncklvkidf", "jsdov");
	inner1.put("wheof", "ijswvo");

	respMap.put(inner1.get("bncklvkidf"), inner);
//	System.out.println(respMap);

	if (!respMap.isEmpty()) {

	}

	String s = "Security (1)";
	String s2 = s.split("\\(")[1].replaceAll("\\)", "").trim();
//		System.out.println("s2-->" + s2);
	Test t = new Test();
//	t.me();

	String sss = "bsdkjfbs 1 badk.fada nadknjsd ndk.n";

//	if(sss.contains("1")) {
//	    sss.split(" ")[];
//	}

	String fee = "FEE RECOVERY SERVICE : Fee Type-2::Valuation Charges:: Event ID :: CNPROBLG";
	System.out.println(fee.split(":")[1].split("-")[1].split("::")[0]);

	String security = "SVTLinkageService : Security (1) : Immovable Fixed Assets : Overdraft ::: SUB_TYPE_SECURITY - ";
	Map<String, String> map = new LinkedHashMap<>();
	String securityName = security.split(":")[1].trim();// Security (3)
	String securityType = security.split(":")[2].trim();// Fixed Deposit (Others)
	String faciltyName = security.split(":")[3].trim().split(",")[0].trim();// Overdraft
//String accountNumber = security.split(":::")[1].trim().split("-")[1].trim();//654738294783
//String subTypeOfSecurity = security.split(",")[1].trim().split("-")[1].trim();// Fixed Deposit/Bank Deposit
	String subTypeOfSecurity = security.split(":::")[1].split("-")[1].trim();

	map.put("SECURITY_NAME", securityName);
	map.put("SECURITY_TYPE", securityType);
	map.put("FACILITY_NAME", faciltyName);
	map.put("SUB_TYPE_SECURITY", subTypeOfSecurity);
	System.out.println(map);

    }

    private int main = 0;
    String EventId = "";

    public void fee() {
	String businessGroup = "BLG";
	String accNo = "", feeAmt = "", feeType = "";

	Map<String, String> GetEXTData = new HashMap<>();
	GetEXTData.put("Fee_Type_1", "Loan Processing Fee");
	GetEXTData.put("Fee_Amount_1", "Yes");
	GetEXTData.put("Account_Number_1", "734405500060");
	GetEXTData.put("LSM_Number", "BLUNNWA6411A:PL:RBC");

	try {
	    for (Map.Entry<String, String> map : GetEXTData.entrySet()) {
		if (map.getKey().contains("Account_Number")) {
		    accNo = map.getValue();
		} else if (map.getKey().contains("Fee_Amount")) {
		    feeAmt = map.getValue();
		} else if (map.getKey().contains("Fee_Type")) {
		    feeType = map.getValue();
		}
	    }
	} catch (Exception e) {
	    e.printStackTrace();
	}
	try {
	    if (("BLG").equalsIgnoreCase(businessGroup)) {
		EventId = "CNPROBLG";
	    } else if (("RIBG").equalsIgnoreCase(businessGroup) || ("RBC").equalsIgnoreCase(businessGroup)) {

		for (Map.Entry<String, String> map : GetEXTData.entrySet()) {

		    if (("Loan Processing Fee").equalsIgnoreCase(map.getValue())) {
			EventId = "CNPFEACL";
		    } else if (("Valuation Charges").equalsIgnoreCase(map.getValue())) {
			EventId = "CNVLCRBC";//
		    } else if (("Legal Fees").equalsIgnoreCase(map.getValue())) {
			EventId = "CNLGCRBC";
		    }
		}
	    } else {
		for (Map.Entry<String, String> map : GetEXTData.entrySet()) {
		    if (("Loan Processing Fee").equalsIgnoreCase(map.getValue())) {
			EventId = "CNOLTFEE";
		    } else if (("Valuation Charges").equalsIgnoreCase(map.getValue())
			    || ("Legal Fees").equalsIgnoreCase(map.getValue())) {
			EventId = "CNCOPOTH";
		    }
		}
	    }
	} catch (Exception e) {
	}
	System.out.println(EventId);
    }

    public void me() {
	Ferrari f = new Ferrari();
	f.forEac();
    }

    public static void mai56473829n(String[] args) {
	String s = "Securioty (1)";
	String s2 = s.split("(")[1].replace(")", "").trim();
	System.out.println("s2-->" + s2);

	Test t = new Test();
//		t.fee();
//		t.fee();
//		Test t = new Test();
//		System.out.println(t.main);
//		t.getmessage();
//		System.out.println(t.main);
//		try {
//			System.out.println(10/0);			
//		}catch(Exception e){
//			e.printStackTrace();
//			writeERRORLogger("Bharat",e);
//		}
//		String sw = "5sk73FSK";
//		s = s.replaceAll("[^A-Za-z]", "");
//		System.out.println(s);
//		gg();
    }

    public static void gg() {
	String requestType = "ACCOUNT AND LIMIT NODE LINKAGE : Overdraft Account No : 45678";

	StringBuilder reuestTypeCondition = new StringBuilder("AND REQUESTTYPE IN (");
	reuestTypeCondition.append("'" + requestType + "',");
	reuestTypeCondition.replace(reuestTypeCondition.length() - 1, reuestTypeCondition.length(), ")");

	System.out.println("Bharat Burle-->" + reuestTypeCondition.toString());
    }

    public String getmessage() {
	this.main = 10;
	return "Sample message ";
    }

    public static void writeERRORLogger(Object input, Exception ex) {
	StackTraceElement stackStrace = Thread.currentThread().getStackTrace()[2];
	String className = stackStrace.getClassName();
	String methodName = stackStrace.getMethodName();
	String fileName = stackStrace.getFileName();
	int lineNumber = stackStrace.getLineNumber();
	String message = "\n\n\nCLASS NAME:    " + className + "\n\n" + "METHOD NAME:   " + methodName + "\n\n"
		+ "FILE NAME:     " + fileName + "\n\n" + "LINE NUMBER:   " + lineNumber + "\n\n" + "INPUT DATA:    "
		+ input + "\n\n\n\n\n";
//	        ERRORLogger.error(message, ex);
	System.out.println(message);

    }

    public static void findFirstRepeatedChar() {
	String name = "Disbursement Hub";
	Set<Integer> set = new HashSet<>();
	OptionalInt firstRepetedChar = name.chars().filter(c -> !set.add(c)).findFirst();
	if (firstRepetedChar.isPresent()) {
	    System.out.println("First Repeated char is ->" + (char) firstRepetedChar.getAsInt());
	} else {
	    System.out.println("First Repeated char not found");
	}
    }

    public static void mai45678n(String[] args) {

	System.out.println(LocalDateTime.now());
	findFirstRepeatedChar();
	try {
	    Thread.sleep(5000);
	} catch (InterruptedException e) {
	    e.printStackTrace();
	}
	System.out.println(LocalDateTime.now());
	String pinstid = "MON-5467890-PRO";
	pinstid = pinstid.replace("MON", "LSM");
	System.out.println(pinstid);

	String ni = "My Name Is JOHN";
	int upper = 0;
	int lower = 0;

	for (int i = 0; i <= ni.length() - 1; i++) {
	    char c = ni.charAt(i);
	    if (!String.valueOf(c).equals(" ")) {
		if (c >= 65 && c < 91) {
		    upper++;
		} else {
		    lower++;
		}
	    }
	}

	int h = 78;
	int j = 90;
	int bigint = (h > j) ? h : j;
	int smallInt = Math.min(h, j);
	System.out.println(smallInt);
	System.out.println(bigint);

	System.out.println("Upper-->" + upper);
	System.out.println("Lower-->" + lower);

	List<Author> authList = Arrays.asList(new Author(1, "Bharat", "Mritunjay", 26.3f, 299, "Male"),
		new Author(32, "Nitesha", "Fire And Blood", 23.2f, 599, "Female"),
		new Author(5, "Bhushan", "Ice and Fire", 20.8f, 699, "Male"),
		new Author(55, "Manjeeta", "Winter is Coming", 30.9f, 799, "Female"));
//		System.out.println("Authors-->"+authList);
//		authList.stream().forEach(System.out::println);

	List<Books> booksList = Arrays.asList(
		new Books("Mahalakshmi", new Author(1, "Bharat", "Mritunjay", 26.3f, 299, "Male")),
		new Books("KK", new Author(32, "Nitesha", "Fire And Blood", 23.2f, 399, "Female")),
		new Books("S Chand", new Author(5, "Bhushan", "Ice and Fire", 20.8f, 699, "Female")),
		new Books("MM", new Author(55, "Manjeeta", "Winter is Coming", 30.9f, 799, "Female")));

//		authList.stream().map(Author::getAuthorName).filter(author->author.ge)

	booksList.stream().forEach(System.out::println);
	long d = booksList.stream().map(Books::getAuthor).filter(author -> author.getGender().equals("Female"))
		.filter(price -> price.getBookPrice() > 500).mapToDouble(Author::getBookPrice).count();
	System.out.println("d-->" + d);
	
	
    }

}

class Ferrari {

    public void forEac() {

	List<String> names = Arrays.asList("Bharat", "Nitesh", "Hritik", "Lakhan", "Vishal");
	List<String> names1 = Collections.nCopies(5, "Bharat");
	Collections.disjoint(names, names1);
//		System.out.println(Collections.disjoint(names, names1));
	Set<String> s = Collections.singleton("Bharat");
//		System.out.println("Singleton-->" + Collections.singleton(names));
//		System.out.println("Singleton-->" + s);
//		System.out.println("names1-->" + names1);
	Map<String, Integer> occurmac = names.stream().collect(Collectors.toMap(num -> num,
		num -> Collections.frequency(names, num), (existingValue, newValue) -> existingValue));
//		System.out.println("Occuramce-->" + occurmac);
//		Collections.rotate(names, names.size());
	Collections.rotate(names, -15);
//		System.out.println(names);

//		----------------------------------------------
	String eg = "Exahdxcskkdbkbckbjdsuimple";
	Map<Character, Integer> map = new HashMap<>();
	for (char c : eg.toCharArray()) {
	    map.put(c, map.getOrDefault(c, 0) + 1);
	}
	System.out.println(map);

	List<Map.Entry<Character, Integer>> liost = new ArrayList<>(map.entrySet());

//		Map<Character, Integer> kk = 
	map.entrySet().stream().sorted((entry1, entry2) -> entry1.getValue().compareTo(entry2.getValue()))
		.forEach(System.out::println);
//				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (k, v) -> k, LinkedHashMap::new));
//		System.out.println("KK" + kk);

    }

}

class Books {
    private String publication;
    private Author author;

    public Books(String publication, Author author) {
	this.publication = publication;
	this.author = author;
    }

    public String getPublication() {
	return publication;
    }

    public Author getAuthor() {
	return author;
    }

    @Override
    public String toString() {
	return "Books [publication=" + publication + ", author=" + author + "]";
    }

}

class Author {
    private Integer id;
    private String authorName;
    private String bookName;
    private float age;
    private double bookPrice;
    private String gender;

    public Author(Integer id, String authorName, String bookName, float age, double bookPrice, String gender) {
	super();
	this.id = id;
	this.authorName = authorName;
	this.bookName = bookName;
	this.age = age;
	this.bookPrice = bookPrice;
	this.gender = gender;
    }

    public Integer getId() {
	return id;
    }

    public String getAuthorName() {
	return authorName;
    }

    public String getBookName() {
	return bookName;
    }

    public float getAge() {
	return age;
    }

    public double getBookPrice() {
	return bookPrice;
    }

    public String getGender() {
	return gender;
    }

    @Override
    public String toString() {
	return "Author [id=" + id + ", authorName=" + authorName + ", bookName=" + bookName + ", age=" + age
		+ ", bookPrice=" + bookPrice + ", gender=" + gender + "]";
    }
}

class Parent {

    int index2;
    String serviceRequestType2;
    LocalDateTime now;
    Object status2;

    public Parent(int index2, String serviceRequestType2, LocalDateTime now, Object status2) {
	super();
	this.index2 = index2;
	this.serviceRequestType2 = serviceRequestType2;
	this.now = now;
	this.status2 = status2;
    }

    public static String customDateInCustomFormat() {
	String customFormatedDate = "January 8th, 2024";

	boolean h = true;

	int i = 789;
	if (i > 10) {
	    h = false;
	}

	if (!h) {
	    System.out.println("h is " + h);
	}
//		LocalDate date = LocalDate.now();
//		DateFormat f = customDateInCustomFormat(customFormatedDate);
//		LocalDate f = LocalDate.parse(customFormatedDate);

	DateTimeFormatter inputformater = DateTimeFormatter.ofPattern("MMMM d['st']['nd']['rd']['th'], uuuu",
		Locale.ENGLISH);
	DateTimeFormatter outputformater = DateTimeFormatter.ofPattern("dd??MM??yyyy");

	LocalDate date = LocalDate.parse(customFormatedDate, inputformater);
	customFormatedDate = date.format(outputformater);
	System.out.println("Date Checkl--->" + customFormatedDate);

	return customFormatedDate;

    }

    public static String traceException(String pinstid, Exception exception) {
	StringBuilder stackTrace = new StringBuilder();
	stackTrace.append(System.lineSeparator() + "EXCEPTION (PINSTID =" + pinstid + ")");
	stackTrace.append(System.lineSeparator() + "Message : " + exception);
	StackTraceElement[] elementArr = Thread.currentThread().getStackTrace();
	for (int i = 0; i < elementArr.length; i++) {
	    if (elementArr[i].toString().startsWith("com.LsmFiServices")
		    || elementArr[i].toString().contains("com.LsmFiServices")) {
		stackTrace.append(System.lineSeparator() + elementArr[i + 1].toString());
	    }
	}
	return stackTrace.toString();
    }

    public static String getFeeID(String input) {
//"FEE RECOVERY SERVICE : Fee Type-2::Valuation Charges:: Event ID :: CNPROBLG";		
	return input.split(":")[1].split("-")[1].split("::")[0];
    }

    @Override
    public String toString() {
	return "Parent [index2=" + index2 + ", serviceRequestType2=" + serviceRequestType2 + ", now=" + now
		+ ", status2=" + status2 + "]";
    }

    public Parent() {
	System.out.println("Parent");
    }
}

class allDOcDetails {
    String name;
}

@Service
class Test2 extends Parent {

    public static String traceExceptiogfn(Exception exception) {
	// Get the stack trace as a string
	StringWriter stringWriter = new StringWriter();
	PrintWriter printWriter = new PrintWriter(stringWriter);
	exception.printStackTrace(printWriter);
	String stackTrace = stringWriter.toString();

	// Get the exception message
	String message = exception.getMessage();

	// Return the concatenated message and stack trace
//	    return "Exeption Message : "+message + "\n and StackTrace : \n" + stackTrace;
	return " Exeption StackTrace >-------> " + stackTrace;
    }

    public static void maigfhdjskan(String[] args) {

	String security = "SVTLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft, ACCOUNT NUMBER :654738294783 ::: SUB_TYPE_SECURITY - Fixed Deposit/Bank Deposit";

	Map<String, String> map = new LinkedHashMap<>();
	String securityName = security.split(":")[1].trim();// Security (3)
	String securityType = security.split(":")[2].trim();// Fixed Deposit (Others)
	String faciltyName = security.split(":")[3].trim().split(",")[0].trim();// Overdraft
	String accountNumber = security.split(":::")[0].trim().split(":")[4];// 654738294783
	String subTypeOfSecurity = security.split(",")[1].trim().split("-")[1].trim();// Fixed Deposit/Bank Deposit

//			map.putAll(productwiseSecurityAmountData(pinstId, securityName, faciltyName.toUpperCase()));
	map.put("SECURITY_NAME", securityName);
	map.put("SECURITY_TYPE", securityType);
	map.put("FACILITY_NAME", faciltyName);
	map.put("SUB_TYPE_SECURITY", subTypeOfSecurity);
	map.put("ACCOUNT_NUMBER", accountNumber);

	System.out.println("map-->" + map);
	System.out.println("bharat-->" + LocalDateTime.now().withNano(0));

	String ss = "FEE RECOVERY SERVICE : Fee Type-2::Valuation Charges:: Event ID :: CNPROBLG";
//		System.out.println(getFeeID(ss));
	String input = "Return the concatenated Return the concatenated message and stack trace";
//		Map<String, Integer> map = findWordsOccurance(input);
//		System.out.println(map);
//	systemDateInCustomFormat();

	String addressLine1 = "null";

	if ((!"".equals(addressLine1)) && (!addressLine1.equals(null)) && ((addressLine1.length() > 45))) {
	    addressLine1 = addressLine1.substring(0, 45);
	}
	System.out.println("address Line --->" + addressLine1);
	LocalDate date = LocalDate.now();
	DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	String formatedDate = date.format(format);

	System.out.println(formatedDate);

    }

    private static Map<String, Integer> findWordsOccurance(String input) {
	Map<String, Integer> map = new LinkedHashMap<>();
	String[] words = input.split(" ");
	for (String word : words) {
	    map.put(word, map.getOrDefault(word, 0) + 1);
	}
	return map;

    }

    List<allDOcDetails> add;

    public static void macvbnmin(String[] args) {

//		List<String> li = Arrays.asList("Mo43dule", "Depl69oyed", "Suc67cess6547fully", "Bharat" );
	List<String> li = new ArrayList<>();
	li.add(null);

	if (!li.isEmpty() && li != null) {
	    System.out.println("List is Not Empty");
	} else {
	    System.out.println("List is Empty");
	}

	String responseXML = "<?xml version='1.0' encoding='UTF-8'?><S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\"><S:Body><ns0:executeServiceResponse xmlns:ns0=\"http://webservice.fiusb.ci.infosys.com\"><executeServiceReturn xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:type=\"xsd:string\"><FIXML xsi:schemaLocation=\"http://www.finacle.com/fixml executeFinacleScript.xsd\""
		+ "	xmlns=\"http://www.finacle.com/fixml\""
		+ "	xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">" + "&lt;Header>"
		+ "&lt;ResponseHeader>" + "&lt;RequestMessageKey>"
		+ "&lt;RequestUUID>CLS_1403202415272139&lt;/RequestUUID>"
		+ "&lt;ServiceRequestId>executeFinacleScript&lt;/ServiceRequestId>"
		+ "&lt;ServiceRequestVersion>10.2&lt;/ServiceRequestVersion>" + "&lt;ChannelId>CLS&lt;/ChannelId>"
		+ "&lt;/RequestMessageKey>" + "&lt;ResponseMessageInfo>" + "&lt;BankId>BM3&lt;/BankId>"
		+ "&lt;TimeZone>GMT+05:30&lt;/TimeZone>"
		+ "&lt;MessageDateTime>2024-03-14T15:27:02.769&lt;/MessageDateTime>"
		+ "&lt;/ResponseMessageInfo>&lt;UBUSTransaction>" + "&lt;Id/>" + "&lt;Status/>"
		+ "&lt;/UBUSTransaction>" + "&lt;HostTransaction>" + "&lt;Id/>" + "&lt;Status>SUCCESS&lt;/Status>"
		+ "&lt;/HostTransaction>" + "&lt;HostParentTransaction>" + "&lt;Id/>" + "&lt;Status/>"
		+ "&lt;/HostParentTransaction>" + "&lt;CustomInfo/>" + "&lt;/ResponseHeader>" + "&lt;/Header>"
		+ "&lt;Body>" + "&lt;executeFinacleScriptResponse>" + "&lt;ExecuteFinacleScriptOutputVO>"
		+ "&lt;/ExecuteFinacleScriptOutputVO>&lt;executeFinacleScript_CustomData>"
		+ "&lt;Cust_Id>583955561&lt;/Cust_Id>&lt;Scheme_Code>CCGEN&lt;/Scheme_Code>&lt;GL_Code>60010&lt;/GL_Code>&lt;Status_Code>KCCRT&lt;/Status_Code>&lt;/executeFinacleScript_CustomData>"
		+ "&lt;/executeFinacleScriptResponse>&lt;/Body>&lt;/FIXML></executeServiceReturn></ns0:executeServiceResponse></S:Body></S:Envelope>";
	String decodedResponse = StringEscapeUtils.unescapeHtml4(responseXML);

	System.out.println(decodedResponse);

	String security = "SVTLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft, ACCOUNT NUMBER :654738294783 ::: SUB_TYPE_SECURITY - Fixed Deposit/Bank Deposit";

	Map<String, String> map = new LinkedHashMap<>();
	String securityName = security.split(":")[1].trim();// Security (3)
	String securityType = security.split(":")[2].trim();// Fixed Deposit (Others)
	String faciltyName = security.split(":")[3].trim().split(",")[0].trim();// Overdraft
	String subTypeOfSecurity = security.split(",")[1].trim().split("-")[1].trim();

	map.put("SECURITY_NAME", securityName);
	map.put("SECURITY_TYPE", securityType);
	map.put("FACILITY_NAME", faciltyName);
	map.put("SUB_TYPE_SECURITY", subTypeOfSecurity);
	System.out.println("Map-->" + map);

	/*
	 * List<String> listt = li.stream().map(e -> { if (e.matches(".*.\\d.*")) {
	 * return new StringBuilder(e.replaceAll("[0-9]", "")).reverse().toString(); }
	 * else { return new StringBuilder(e).reverse().toString(); }
	 * }).collect(Collectors.toList());
	 * 
	 * // System.out.println("reversed String List-->"+listt);
	 * 
	 * //List<String> kk = li.stream().map(e -> new
	 * StringBuilder(e.replaceAll("[0-9]",
	 * "")).reverse().toString()).collect(Collectors.toList()); List<String> kk =
	 * li.stream().map(e -> new StringBuilder(e.replaceAll("\\d",
	 * "")).reverse().toString()).collect(Collectors.toList()); // List<String> kk =
	 * li.stream().map(e -> new StringBuilder(e.replaceAll("\\d",
	 * "")).reverse().toString().equals(e.toString())).collect(Collectors.toList());
	 * li.stream().map(e->e.equals(e)).forEach(System.out::println); //
	 * li.stream().forEach((e) // li .stream().forEach((x) ->
	 * x.stream().forEach(System.out::println));
	 * 
	 */

	String sentence = "alex brian charles alex charles david eric david";

	List<String> wordsList = Arrays.stream(sentence.split(" ")).collect(Collectors.toList());
	Set<String> tempSet = new HashSet<>();

	List<String> duplicateWords = wordsList.stream().filter(w -> !tempSet.add(w)).collect(Collectors.toList());
	System.out.println("duplicateWords--->" + duplicateWords);
//		
//		Map<String, Integer> dupWordsMapWithCount = wordsMapWithCount.entrySet()
//			    .stream().filter(e -> e.getValue() > 1)
//			    .collect(Collectors.toMap(Entry::getKey, Entry::getValue));

	List<String> wordssList = Arrays.stream(sentence.split(" ")).collect(Collectors.toList());

	Map<String, Integer> wordsMapWithCount = wordssList.stream()
		.collect(Collectors.toMap(Function.identity(), word -> 1, Math::addExact));

	System.out.println("wordsMapWithCount------>" + wordsMapWithCount);

    }

    public static Map<String, String> getIndividualDataForURCC(String inputString) {

//		System.out.println(bbbb);
	List<Map<String, String>> l1 = new LinkedList<Map<String, String>>();

	Map<String, String> map11 = new LinkedHashMap<>();
	map11.put("bkcs", "bjsdgh");
	map11.put("bsdfkcs", "bjsdgh");
	map11.put("bfkcs", "bjsdgh");
	map11.put("bkfdcs", "bjsdgh");
	l1.add(map11);

	for (Map<String, String> m : l1) {
	    m.put("Bharat", "Bharat");
	    m.putAll(map11);
	}
	System.out.println("List------::::::::------>" + l1);

	List<String> LL = new ArrayList<>();
	LL.add("dsgf");
	LL.add("sdf");
	LL.add("sdfwe");
	LL.add("kjfk");
	System.out.println("LL-->" + LL);
	LL.clear();
	System.out.println("LLL-->" + LL);

	Map<String, String> outputMap = new HashMap<>();
	String operation = inputString.split(",")[0].split(" ")[2].trim();
	String custId = inputString.split("::")[1].split(",")[0].trim();
	String refNumber = inputString.split("::")[2].trim();
	System.out.println("Operation -->" + operation);
	System.out.println("custId -->" + custId);
	System.out.println("refNumber -->" + refNumber);
	return outputMap;
    }

    public static void mvhefwdkjasain(String[] args) throws InterruptedException {
//		maijssjsjn();
//		getIndividualDataForURCC("LEI NUMBER ADD SERVICE, CUST_ID :: 658268648, REFERENCE_NUMBER :: 54637289R789");

	String sss = "M/S Aditya & Raj Interna".replaceAll("[^a-zA-Z0-9 ]", "");
//		sss.replaceAll("[^a-zA-Z0-9 ]", "");
	System.out.println(sss);

//		List<Integer> nos = new ArrayList<>();

	Integer[] arrr = { 23, 4, 5, 6, 57, 64, 44, 32, 34, 87, 76 };

	List<Integer> nos = Arrays.asList(arrr);

	List<Integer> nn = nos.stream().filter(i -> i != 57).filter(i -> i != 87).collect(Collectors.toList());
	System.out.println("Bharats List-->" + nn);

//		nos.remove("0");
	System.out.println("Mintukumar List--->" + nos);

	String gg = "LEI_URCC_NUMBER_ENQUIRY, CUSTID :: 658268648";
	System.out.println("cccccccccccccuuuuuuuuuu--z.-->" + gg.split("::")[1].trim());

	String a = "gkhk";
	String bb = "DEF";

	if (a.equals("ABC") || bb.equals("DEF")) {
	    System.out.println("into if");
	} else {
	    System.out.println("into else");

	}

	System.out.println(LocalDateTime.now());
	System.out.println("Byte max-->" + Byte.MAX_VALUE + " Byte min-->" + Byte.MIN_VALUE);
	System.out.println("Integer max-->" + Integer.MAX_VALUE + " Integer min-->" + Integer.MIN_VALUE);
	int i = 129;
	byte b = (byte) i;
	int j = (int) b;
	System.out.println("b-->" + b);
	System.out.println("i-->" + j);

	System.out.println(LocalDateTime.now());

//		Optional<Boolean> urrccPresent =  allDOcDetails.stream().map( allDocDet -> allDocDet.getDocCode().equalsIgnoreCase("URCC")).findFirst();

	Map<String, List<String>> mappp = new HashMap<>();
	List<String> ll = new ArrayList<>();
	ll.add("dsgf");
	ll.add("sdf");
	ll.add("sdfwe");
	ll.add("kjfk");
	mappp.put("Bharat", ll);

	List<String> lll = new ArrayList<>();
	lll.add("dsgf");
	lll.add("sdf");
	lll.add("sdfwe");
	lll.add("kjfk");

	mappp.put("Bharat", lll);

	for (Map.Entry<String, List<String>> map : mappp.entrySet()) {
	    List<String> acNoList = map.getValue();
	    System.out.println(map.getKey());
	    System.out.println(acNoList);
	    if (!acNoList.isEmpty()) {

		for (int g = 0; g < acNoList.size(); g++) {

		}
	    }
	}
    }

    public Test2() {
	super();
	System.out.println("Test2 0 param");
    }

    public Test2(int i) {
	System.out.println("Test2 params");
    }

    public static void maijssjsjn() throws InterruptedException {
	String security = "SVTLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft /SUB_TYPE_SECURITY - Fixed Deposit/Bank Deposit";

	Map<String, String> map = new LinkedHashMap<>();
	String securityName = security.split(":")[1].trim();// Security (3)
	String securityType = security.split(":")[2].trim();// Fixed Deposit (Others)
	String faciltyName = security.split(":")[3].trim().split("/")[0].trim();// Overdraft
	String subTypeOfSecurity = security.split("/")[1].trim().split("-")[1].trim();

	map.put("SECURITY_NAME", securityName);
	map.put("SECURITY_TYPE", securityType);
	map.put("FACILITY_NAME", faciltyName);
	map.put("SUB_TYPE_SECURITY", subTypeOfSecurity);

	Map<String, String> mn = new LinkedHashMap<>();
//		{Fee_Type_2=ROC Charges, Fee_Amount_2=100.00, Is_Amount_to_be_recovered_2=Yes, Account_Number_2=000505034603, LSM_Number=, Remark=:BLUNYWA0032A:PL:BLG}
	mn.put("Fee_Type_2", "Bhabadkv");
	mn.put("Fee_Amount_2", "67890");
	mn.put("Is_Amount_to_be_recovered_2", "yes");
	mn.put("Account_Number_2", "4567897890");
	mn.put("LSM_Number", "345678fds45678");
	System.out.println("Map Data --->" + map);

	String k = "";
	for (String key : mn.keySet()) {
	    if (key.contains("Fee_Type_")) {
		k = key.split("_")[2];
		break;
	    }
	    System.out.println("Key Check-->" + key);
	}
	System.out.println("keyCheck -- >" + k);
//		Map.Entry<String, String> m0 = map.entrySet();

    }

//
//		String ss="hdhd||hfhfh||gjgu||ghgyu";
//		String[] ds = ss.split(",", 0);
//		System.out.println("D:\\war files\\UAT Wars\\11.01.2024--->"+ss.split(",", 0));
//		System.out.println("D:\\war files\\UAT Wars\\11.01.2024--->"+ds);

    /*
     * // Map B Map<String, String> mainServices = new LinkedHashMap<>();
     * mainServices.put("Parent Limit Node", "P");
     * mainServices.put("Child Limit Node", "C");
     * 
     * // Map C Map<String,List<String>> sequenceMaster = new LinkedHashMap<>();
     * List<String> servicesList = new LinkedList<>();
     * servicesList.add("Sanction Limit"); servicesList.add("Account Linkage");
     * servicesList.add("PSL"); servicesList.add("Rate Of Interest Linkage");
     * sequenceMaster.put("Child Limit Node", servicesList);
     * 
     * System.out.println("sequenceMaster----->"+sequenceMaster);
     * 
     * 
     * 
     */
//	}

    public static void handleException(Exception e) {
	System.out.println("Exception: " + e.getMessage());
	for (StackTraceElement element : e.getStackTrace()) {
	    System.out.println("  at " + element.getClassName() + "." + element.getMethodName() + "("
		    + element.getFileName() + ":" + element.getLineNumber() + ")");
	}
    }

    public static void ee() {
	try {
	    // Your code that may throw an exception
	    int result = 10 / 0; // Example of causing an ArithmeticException
	} catch (Exception e) {
	    // Print the exception message and line number
	    String exMessage = e.getMessage();
	    String specificExceptions = "";
	    for (StackTraceElement element : e.getStackTrace()) {
//				System.out.println("  at " + element.getClassName() + "." + element.getMethodName() + "("+ element.getFileName() + ":" + element.getLineNumber() + ")");
		specificExceptions = "  at " + element.getClassName() + "." + element.getMethodName() + "("
			+ element.getFileName() + ":" + element.getLineNumber() + ")";
		System.out.println("Exception::" + exMessage + "\n " + specificExceptions);
	    }
	}
    }

    static void gd64gd() {
	gdgd();
    }

    static void gdgd() {
	try {
	    int result = 10 / 0;
	} catch (Exception e) {
	    handleException(e);
	}
    }

    public static void nit() {
	int[] arr = { 23, 43, 5, 66, 75, 43, 23 };
	List<Integer> list = new ArrayList<>();
	Set<Integer> s = new HashSet<>();

//		find duplicate elements

	Arrays.stream(arr).filter(n -> !s.add(n)).forEach(System.out::println);

    }
//		Arrays.sort(arr);
    /*
     * 
     * for (int i = 0; i < arr.length-1; i++) { if (arr[i]==arr[i+1]) {
     * //System.out.println("Duplicate numbers->"+arr[i]); } }
     */
    /*
     * Map<Integer,Long> occurance =
     * Arrays.stream(arr).boxed().collect(Collectors.groupingBy(i->i,Collectors.
     * counting())); occurance.forEach((num,count)->{ if(count>1) {
     * System.out.println(num); } });
     * 
     * 
     * Arrays.stream(arr).map(a->a*2).forEach(System.out::println);
     * 
     * // Set<Integer> s = new HashSet<>(); // Arrays.stream(arr).f //
     * Arrays.stream(arr).filter(a -> a%2!=0).forEach(System.out::println); }
     * 
     * 
     * 
     * public static void maindsakdsfkn(String[] args) {
     * 
     * for (int i = 1; i <= 5; i++) {
     * 
     * switch (i) { case 1: System.out.println("case1"); continue; case 2:
     * System.out.println("case2"); continue; case 3: System.out.println("case3");
     * continue; case 4: System.out.println("case4"); continue; case 5:
     * System.out.println("case5"); continue; case 6: System.out.println("case6");
     * continue; case 7: System.out.println("case7"); continue; case 8:
     * System.out.println("case8"); continue; case 9: System.out.println("case9");
     * continue; default: System.out.println("default"); }
     * 
     * } }
     * 
     * public static void msdsdain(String[] args) { List<String> list = new
     * ArrayList<>();
     * 
     * Map<String, String> m = new HashMap<String, String>(); m.put("BB_1",
     * "Bharat"); System.out.println(m);
     * 
     * list.add("12"); list.add("13"); list.add("44"); list.add("13");
     * list.add("86"); list.add("145"); list.add("89"); list.add("13");
     * 
     * 
     * Collections.sort(list); System.out.println(list); /*
     * System.out.println("Size-->"+ list.size()); long l =
     * list.stream().filter((a)->a % 2!=0).count(); long l2 =
     * list.stream().filter((a)->a % 2==0).count(); list.stream().filter((a)->a %
     * 2==0).forEach(System.out::println); System.out.println(l);
     */
//	{
//		List<String> l1 = new ArrayList<>();
//
//		l1.add("Tata");
//		l1.add("Rolls Roys");
//		l1.add("Audi");
//		l1.add("BMW");
//		l1.add("Lexus");
//		l1.add("Dogde");
//		l1.add("Mini Cooper");
//		l1.add("Bently");
//		l1.add("Tesla");
//		l1.add("Land Rover");
//
//		l1.stream().filter((a) -> a.startsWith("T")).forEach(System.out::println);
//
//		long count = l1.stream().filter((a) -> a.startsWith("B")).count();
//
//		System.out.println(count);
//		l1.forEach((a)->System.out.println(a));

//	}
//
//	public static String customDateFormat1() {
//		String customFormatedDate = "";
//		LocalDate date = LocalDate.now();
//		DateTimeFormatter formater = DateTimeFormatter.ofPattern("dd-MM-yyyy");
//		customFormatedDate = date.format(formater);
//		System.out.print(customFormatedDate);
//		return customFormatedDate; // dd-MM-yyyy
//
//	}
//
//	public static void maskdvsdkin(String[] args) {
//		customDateFormat1();

//		String security = "HDCLMLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft ACCOUNT NUMBER :000505034601 ::: SUB_TYPE_SECURITY :: Fixed Deposit/Bank Deposit";
//		String security = "HDCLMLinkageService : Security (3) : Fixed Deposit (Others) : Overdraft ACCOUNT NUMBER :000505034601 ::: SUB_TYPE_SECURITY - Fixed Deposit/Bank Deposit";
//				
//				String securityName = security.split(":")[1].trim();//Security (3)
//				String securityType = security.split(":")[2].trim();//Fixed Deposit (Others)
//				String faciltyName = security.split(":")[3].trim().split("ACCOUNT NUMBER")[0].trim();//Overdraft
//				String accountNumber = security.split(":")[4].trim().split("&")[0].trim();//000505034601
//				String subTypeOfSecurity = security.split(":::")[1].trim().split("-")[1].trim();//Fixed Deposit/Bank Deposit
//				
//				System.out.println("securityName-->"+securityName);
//				System.out.println("securityType-->"+securityType);
//				System.out.println("faciltyName-->"+faciltyName);
//				System.out.println("accountNumber-->"+accountNumber);
//				System.out.println("subTypeOfSecurity-->"+subTypeOfSecurity);
//	}

    public static void mhdhdain(String[] args) {
//		millionString("1");
	String asd = "Security (1)";
	if (asd.contains("(") && asd.contains(")")) {
	    System.out.print(asd.substring(asd.indexOf("(") + 1, asd.indexOf(")")).trim());
	} else {
	    System.out.println("Bharat Null");
	}

    }

    public static void mgsgsgsain(String[] args) {
	rotateDate("2024-11-23");

	List<Map<String, String>> list = new ArrayList<Map<String, String>>();
	Map<String, String> map1 = new HashMap<String, String>();
	Map<String, String> map2 = new HashMap<String, String>();

	map1.put("1", null);
	map1.put("2", "Mintu");
	map1.put("3", "Azhar");

	System.out.println("Map 1-->" + map1);

	map1.compute("1", (key, value) -> (value == null) ? "Bharat_Burle1" : "Bharat_Burle2");
	System.out.println("Map 1-->" + map1);

//		map2.put("4", "Hritik");
//		map2.put("5", "Mayank");
//		map2.put("6", "Bhushan");
//		System.out.println("Map 2-->"+map2);
//		map1.putAll(map2);
//		System.out.println("combined Map-->"+map1);

    }

    public static String rotateDate(String value) {

	String formatedVal = "";
	if (value != null) {
	    if (!value.equals("") && !value.equals("null")) {
		if (value.contains("-")) {
		    String[] obj = value.split("-");
		    formatedVal = obj[2] + "-" + obj[1] + "-" + obj[0];
		}
	    }
	}
	System.out.println(formatedVal);
	return formatedVal;

    }

    public static String millionString(String inputValue) {
	Double d = 0d;

	if (inputValue != "" && inputValue != null) {
	    d = Double.parseDouble(inputValue);
	}

	Double value = d * 1000000;
	DecimalFormat df = new DecimalFormat("0.###");
	String a = df.format(value);
	System.out.println(a);
	return a;
    }

    public static void mhdjain(String[] args) {
//		String s1 = "674585.74";

	String apportionedValueInString = millionString("");
	apportionedValueInString = apportionedValueInString.equals("0") ? "" : apportionedValueInString;
	System.out.println(apportionedValueInString.isEmpty());

	System.out.println("ksdjsdfhk " + apportionedValueInString);
//		BigDecimal bd = new BigDecimal(s1);
//		BigDecimal dh = new BigDecimal(1000000);
//
//		System.out.println(bd.multiply(dh));

    }

    @SuppressWarnings("unused")
    public static void maindfdds(String[] args) {
	String s = "";
	long num = 0L;

	Double l = Double.parseDouble(s);
	if (!"".equals(s) || s != null) {
	    num = (long) (l * 1000000);
	} else {
	    num = Long.parseLong(s);
	}
	System.out.println(num);

	System.out.println(num);
//		BigInteger b  =BigInteger.valueOf(l*1000000) ;
//		System.out.println("I in double -->"+b);
//		
//		long k = Long.parseLong(s.split("\\.")[0]);
//		System.out.println(k);
//		
//		Float f = Float.parseFloat(s);
//		System.out.println("Flot---"+f*1000000);
//		BigInteger b = new BigInteger(s);
//		System.out.println(b);
    }

//	public static void mahfkkin(String[] args) {
//		
//		String subTypesofSecurity = "[\"ABC1\",\"ABC2\"]";
//		System.out.println(subTypesofSecurity);
//		
//		String cleanedString = subTypesofSecurity.replaceAll("\\[|\\]|\"", "");
//		String cleanedString1 = cleanedString.replaceAll("\\[|\\]|\"", "");
//		System.out.println(cleanedString);
//		
//		String[] subTypesofSecurityArray = cleanedString.split(",");
//		
//		System.out.println(subTypesofSecurityArray.length);
//		for(int i= 0; i<subTypesofSecurityArray.length;i++) {
//			System.out.println(subTypesofSecurityArray[i]);
//			
//		}
//		
////		System.out.println(Arrays.asList(subTypesofSecurityArray));
//	}
//	
//	

    public static void maindsdf(String[] args) {
	Test2 t = new Test2();
	t.main();
    }

    public void hhh(String check) {
	System.out.println(check);
    }

    public void main() {

	this.hhh("hsdkdsfhkkdsh");

//		List<Integer> injjt =  new ArrayList<>();
//		injjt.add(1);
//		injjt.add(1);
//		injjt.add(1);
//		injjt.add(1);
//		injjt.add(1);
//		injjt.add(1);
//System.out.println(injjt.size());		
//		
//		int [] arr = {1,2,3,4,5,6};
//		
//		for(int i=0; i<=arr.length; i++) {
//			System.out.println("before if  "+i);
//			if(i==4) {
//				System.out.println("into if "+i);
//				continue;
//			}
//			System.out.println("After  if  "+i);
//		}
//		
    }

    public static void mainjdlds(String[] args) {

	String str = "01234567";

	System.out.println(str.length());
	if (str.length() <= 8) {
	    System.out.println(str.substring(0, 7).length());
	}

	if ("".equals("")) {
	    System.out.println("true");
	}
	System.out.println(commonUtility.rotateDate(OperationUtillity.NullReplace(null)));

//		String [] wordsArr =str.split(" ");
//		List<String> list = new ArrayList<>();
//		list = Arrays.asList(wordsArr);
//		System.out.println(list);
//		
//		for(int i =0; i<list.size(); i++) {
//			for(String word : list) {
//				int count = 1;
//				if(word.equals(list.get(i))) {
//					System.out.println(list.get(i)+"--->"+count++);
//				}
//			}
//		}

//		for(int i=0; i <wordsArr.length;i++) {
//			int count =1;
//			for(String word :wordsArr) {
//				if(word.equals(wordsArr[i])) {
//					System.out.println("Count of \""+wordsArr[i]+"\" is "+count++);
//				}
//			}
//		}

    }

    public static void mainhd(String[] args) {

	List<Integer> l1 = new ArrayList<>();

	l1.add(12);
	l1.add(13);
	l1.add(44);
	l1.add(13);
	l1.add(86);
	l1.add(00);
	l1.add(145);
	l1.add(89);
	l1.add(13);

	int target = 13;
	int fstIndex = -1;
	int last = -1;

	for (int i = 0; i < l1.size(); i++) {
	    if (l1.get(i) == target) {
		if (fstIndex == -1) {
		    fstIndex = i;
		}
		last = i;
	    }
	}

	System.out.println(fstIndex);
	System.out.println(last);

//		List<Integer> l2 = new ArrayList<Integer>();
//
//		for (int i = 1; i < l1.size(); i++) {
//			if (l1.get(i) == 13) {
//				l2.add(i);
//			}else if(!l1.contains(13)) {
////				l2.add(-1);
//				System.out.println(-1);
//				break;
//			}
//		}
//		System.out.println(l2.get(0));
//		System.out.println(l2.get(l2.size() - 1));

    }

    public static void maina(String[] args) {
	Double d = 0d;
	String inputValue = "45";

	if (inputValue != "" && inputValue != null) {
	    d = Double.parseDouble(inputValue);
	}

	Double value = d * 1000000;
	DecimalFormat df = new DecimalFormat("0.###");
	String a = df.format(value);

	System.out.println(a);

	LocalDateTime ldt = LocalDateTime.now();
	System.out.println("DATYE TIME -->" + ldt);

	String NAME_OF_FIRST_BANK = ",Bharat Burle, bhushan";

	if (NAME_OF_FIRST_BANK != "") {

	    if (NAME_OF_FIRST_BANK.contains(",")) {
		NAME_OF_FIRST_BANK = NAME_OF_FIRST_BANK.substring(1);
		NAME_OF_FIRST_BANK = NAME_OF_FIRST_BANK.substring(0, NAME_OF_FIRST_BANK.indexOf(","));
	    }
	}
	System.out.println(NAME_OF_FIRST_BANK);

//		System.out.println(NAME_OF_FIRST_BANK);

    }

    public static void main14(String[] args) {

	List<Map<String, String>> list1 = new ArrayList<>();
	List<Map<String, String>> list2 = new ArrayList<>();

	Map<String, String> map1 = new HashMap<>();
	map1.put("NAME", "Bharat");
	map1.put("NAME2", "Bharat");
	map1.put("NAME3", "Bharat");
	list1.add(map1);

	Map<String, String> map2 = new HashMap<>();
	map2.put("NA", "Bharat");
	map2.put("NAM", "Bharat");
	map2.put("NAM3", "Bharat");
	list2.add(map2);

	Iterator<Map<String, String>> itr = list2.iterator();
	while (itr.hasNext()) {
	    Map<String, String> tempMap = itr.next();

	}

//	for(Map<String,String> MAP3 : list1) {
//	Map<String, String > map4 =new HashMap<String, String>();
//		MAP3.putAll(map2);
//	}
//	map1.put("test", "Bharat");

//	System.out.println(list1);

	Iterator<Map<String, String>> itr1 = list1.iterator();
	while (itr.hasNext()) {
	    Map<String, String> m2 = itr.next();
	    m2.put("TEST!", "Bharat");
	}
	System.out.println(list1);
    }

    public static void main13(String[] args) {

////		while (rs.next()) {
//
////			if (!"".equals(rs.getString("SECURITY_NAME"))
////					&& !("Cheque (PDC)".equalsIgnoreCase(rs.getString("SECURITY"))) && "Yes".equalsIgnoreCase(
////							OperationUtillity.NullReplace(rs.getString("SECURITY_CREATED")))) {
//				Map<String, String> map_data = new LinkedHashMap<>();
////				map_data.put("SECURITY_NAME", OperationUtillity.NullReplace(rs.getString("SECURITY_NAME")));
////				map_data.put("APPORTIONED_VALUE",OperationUtillity.NullReplace(rs.getString("APPORTIONED_VALUE")));
////				map_data.put("SECURITY_TYPE", OperationUtillity.NullReplace(rs.getString("SECURITY")));
////				map_data.put("SECURITY_SUBMISSION_DATE",OperationUtillity.NullReplace(rs.getString("SECURITY_SUBMISSION_DATE")));
////				map_data.put("SECURITY_CREATED",OperationUtillity.NullReplace(rs.getString("SECURITY_CREATED")));
////				map_data.put("REVIEW_DATE", OperationUtillity.NullReplace(rs.getString("REVIEW_DATE")));
////				map_data.put("AREA", OperationUtillity.NullReplace(rs.getString("AREA")));
////				map_data.put("ROAD", OperationUtillity.NullReplace(rs.getString("ROAD")));
////				map_data.put("LANDMARK", OperationUtillity.NullReplace(rs.getString("LANDMARK")));
////				map_data.put("PINCODE", OperationUtillity.NullReplace(rs.getString("PINCODE")));
////				map_data.put("DISTRICT", OperationUtillity.NullReplace(rs.getString("DISTRICT")));
////				map_data.put("CITY", OperationUtillity.NullReplace(rs.getString("CITY")));
////				map_data.put("STATE", OperationUtillity.NullReplace(rs.getString("STATE")));
////				map_data.put("COUNTRY", OperationUtillity.NullReplace(rs.getString("COUNTRY")));
//
//				try {
////					map_data.putAll(svtCommonData);
//					for (Map<String, String> securityWiseMap : securityWiseOtherDetailsListofMap) {
//						if (OperationUtillity.NullReplace(rs.getString("SECURITY")).equalsIgnoreCase(
//								OperationUtillity.NullReplace(securityWiseMap.get("SECURITY_TYPE")))) {
//
//							map_data.put("REF_CODE",
//									OperationUtillity.NullReplace(securityWiseMap.get("REFERANCE_CODE")));
//							map_data.put("SEELING_LIMIT",
//									OperationUtillity.NullReplace(securityWiseMap.get("SEELING_LIMIT")));
//							map_data.put("REFERANCE_CODE",
//									OperationUtillity.NullReplace(securityWiseMap.get("REFERANCE_CODE")));
//							map_data.put("DERIVED_VALUE",
//									OperationUtillity.NullReplace(securityWiseMap.get("DERIVED_VALUE")));
//						}
//					}
//					// adding city code into main map
//					for (Map<String, String> securityWiseCityCodeMap : securityWiseCityCodesListofMap) {
//
//						String secName = OperationUtillity.NullReplace(rs.getString("SECURITY_NAME"));
//						secName = secName.replaceAll("[()]", "");
//						String[] secNameArray = secName.split(" ");
//						secId = secNameArray[1];
//						if (secId.equals(securityWiseCityCodeMap.get("ID"))
//								&& OperationUtillity.NullReplace(rs.getString("SECURITY"))
//										.equalsIgnoreCase((securityWiseCityCodeMap.get("SECURITY_TYPE")))) {
//							map_data.putAll(securityWiseCityCodeMap);
//						}
//					}
//
//					Iterator<Map<String, String>> itr = securityWiseCollateralCodesListofMap.iterator();
//					while (itr.hasNext()) {
//						Map<String, String> refMap = itr.next();
//						if (secId.equals(refMap.get("ID")) && OperationUtillity.NullReplace(rs.getString("SECURITY")).equalsIgnoreCase((refMap.get("SECURITY_TYPE")))) {
//							refMap.putAll(map_data);
//						}
//					}			
//					// adding collateral code into main map
//					for (Map<String, String> securityWiseCollateralCodeMap : securityWiseCollateralCodesListofMap) {
//
//						if (secId.equals(securityWiseCollateralCodeMap.get("ID"))
//								&& OperationUtillity.NullReplace(rs.getString("SECURITY")).equalsIgnoreCase(
//										(securityWiseCollateralCodeMap.get("SECURITY_TYPE")))) {
////                    							map_data.putAll(securityWiseCollateralCodeMap);
//							securityWiseCollateralCodeMap.putAll(map_data);
////							securityWiseCollateralCodesListofMap.add(e)
////							securityWiseCollateralCodeMap.putAll(map_data);
//						}
//					}
//				} catch (Exception e) {
//					logger.error("There is problem while putting REF_CODE and svtCommonData in map_data"
//							+ OperationUtillity.traceException(e));
//				}
////				finalListOfMap.add(map_data);
//			}
//		}		

    }

    public static void main12(String[] args) {
	String soapMessage = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
		+ "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:web=\"http://webservice.fiusb.ci.infosys.com\">"
		+ "   <soapenv:Header/>" + "   <soapenv:Body>" + "      <web:executeService>"
		+ "         <arg_0_0><![CDATA[<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
		+ "<FIXML xmlns=\"http://www.finacle.com/fixml\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
		+ "   <Body>" + "      <executeFinacleScriptRequest>" + "         <executeFinacleScript_CustomData>"
		+ "            <Address_Line1>+addressLine1</Address_Line1>"
		+ "            <Address_Line2>addressLine2</Address_Line2>"
		+ "            <Assessed_Value>6732</Assessed_Value> "
		+ "            <Ceiling_Limit>100</Ceiling_Limit> " + "            <Charge_Amount>200</Charge_Amount> "
		+ "            <City>Khan</City> " + "            <Collateral_Class>baskgadfi</Collateral_Class> " //
		+ "            <Collateral_Code>12334</Collateral_Code> "
		+ "            <Collateral_Group>01RES</Collateral_Group> " // hard coded
		+ "            <Collateral_Value>32235</Collateral_Value> "
		+ "            <DueDate_For_Visit>8943</DueDate_For_Visit> "
//					    + "            <From_Deried_Value>"+OperationUtillity.NullReplace(SVTData.get("DERIVED_VALUE"))+"</From_Deried_Value>" 
//					    +"            <Inspected_Value>NA</Inspected_Value>" 	//hard coded
//					    +"            <Inspection_Type>NA</Inspection_Type>" //hard coded
//					    +"            <Last_Valuation_Date>" +last_Valuation_Date+"</Last_Valuation_Date>" //dd-MM-yyyy 
//					    + "            <Nature_Of_Charge>"+OperationUtillity.NullReplace(SVTData.get("REF_CODE")) +"</Nature_Of_Charge>"
//					    + "            <Notes>" +OperationUtillity.NullReplace(SVTData.get("LSM_NUMBER")) + "</Notes>"
//					    +"            <Particular_AddressLine1>" + addressLine1 +" </Particular_AddressLine1>" 
//					    + "           <Particular_AddressLine2>" +addressLine2 + "</Particular_AddressLine2>" 
//					    +"            <Particular_City>"+cityCode+"</Particular_City>"  
//					    +"            <Particular_Notes>"+OperationUtillity.NullReplace(SVTData.get("LSM_NUMBER")) +"</Particular_Notes>" 
//					    +"            <Particular_PostalCode>"+SVTData.get("PINCODE")+"</Particular_PostalCode>" 
//					    +"            <Particular_PostalCode>"+SVTData.get("PINCODE") ==""?SVTData.get("PINCODE"):"NA"+"</Particular_PostalCode>"  //if null then put NA
//					    +"            <Particular_State>"+SVTData.get("STATE")+"</Particular_State>" 
//					    +"            <Particular_State>"+SVTData.get("STATE") ==""? SVTData.get("STATE"):("NA")+"</Particular_State>" 
//					    +"            <Postal_Code>"+SVTData.get("PINCODE")+"</Postal_Code>"  
//					    +"            <Postal_Code>"+SVTData.get("PINCODE") ==""? SVTData.get("PINCODE"):("NA")+"</Postal_Code>"  
//					    +"            <Property_Doc_No>NA</Property_Doc_No>" //hard coded
//					    +"            <Property_Owner>"+SVTData.get("NAME_OF_SECURITY_PROVIDER")+"</Property_Owner>" //hard coded   name of se
//					    +"            <Receipt_Date>"+sys_date+"</Receipt_Date>" 
//					    +"            <Registration_Auth>ADSR</Registration_Auth>" 	//hard coded
//					    +"            <Registration_Date>"+sys_date+"</Registration_Date> " 	
//					    +"            <State>"+SVTData.get("STATE")+"</State>"// varil state
//					    + "            <Visit_Date>"+ commonUtility.rotateDate(SVTData.get("REVIEW_DATE"))+"</Visit_Date>"//
//					    +"         </executeFinacleScript_CustomData>" 
		+ "         <ExecuteFinacleScriptInputVO>"
		+ "            <requestId>FI_LodgeCollateral_Immov.scr</requestId>"
		+ "         </ExecuteFinacleScriptInputVO>" + "      </executeFinacleScriptRequest>" + "   </Body>"
		+ "   <Header>" + "      <RequestHeader>" + "         <MessageKey>"
		+ "            <ChannelId>CLS</ChannelId>" + "            <LanguageId></LanguageId>"
//					    + "            <RequestUUID>" +requestUuid + "</RequestUUID>" 
		+ "            <ServiceRequestId>executeFinacleScript</ServiceRequestId>"
		+ "            <ServiceRequestVersion>10.2</ServiceRequestVersion>" + "         </MessageKey>"
		+ "         <RequestMessageInfo>" + "            <ArmCorrelationId></ArmCorrelationId>"
		+ "            <BankId>BM3</BankId>" + "            <EntityId></EntityId>"
		+ "            <EntityType></EntityType>"
//					    + "            <MessageDateTime>" +msgDateTime+ "</MessageDateTime>" 
		+ "            <TimeZone></TimeZone>" + "         </RequestMessageInfo>" + "         <Security>"
		+ "            <FICertToken></FICertToken>" + "            <SSOTransferToken></SSOTransferToken>"
		+ "            <RealUser></RealUser>" + "            <RealUserLoginSessionId></RealUserLoginSessionId>"
		+ "            <RealUserPwd></RealUserPwd>" + "            <Token>" + "               <PasswordToken>"
		+ "                  <Password></Password>" + "                  <UserId></UserId>"
		+ "               </PasswordToken>" + "            </Token>" + "         </Security>"
		+ "      </RequestHeader>" + "   </Header>" + "</FIXML>]]></arg_0_0>" + "      </web:executeService>"
		+ "   </soapenv:Body>" + "</soapenv:Envelope>";
	System.out.println(soapMessage);
    }

    public static void main9(String[] args) {

//		String line = "Now I am become death  the destroyer of worlds";
	String line = "Now I became death, the destroyer of worlds death death death";

	String[] splittedline = line.split(" ");
	String checkWord = "death";
	int count = 0;
	for (String word : splittedline) {

	    if (checkWord.equalsIgnoreCase(word)) {
		count++;
	    }
	}
	System.out.println("Occureance of given word is -->" + count);

	String s = "Security (1)";
	s = s.replaceAll("[()]", "");
	String[] ss = s.split(" ");
	String sss = ss[1];

	Properties p = System.getProperties();
//		System.out.println(p);
	System.getProperty("java.home");
	System.out.println(System.getProperty("java.home"));
	System.out.println(System.getProperty("user.home"));
	System.out.println(System.getProperty("user.dir"));

	// Remove parentheses
	String withoutBrackets = s.replaceAll("[()]", "");
	String[] parts = withoutBrackets.split(" ");
	String number = parts[1];
	System.out.println(number);

    }

    public static void main8(String[] args) {

	String input = "[\"Current Asset-Loans And Advances\"]";
	System.out.println(input);

	String cleanedInput = input.replaceAll("\\[|\\]|\"", "");
//		                String withoutQuotes = cleanedInput.replace("\"", "");
	String[] values = cleanedInput.split(",");
//		                String[] values = withoutQuotes.split(",");

	// Print the values
	for (String value : values) {
	    System.out.println(value);
	}
    }

    public static void main7(String[] args) {
	LocalTime time = LocalTime.now();
	System.out.println(time);

    }

    public static void main6(String[] args) throws ParseException {
	String outputDate = "";
	Date date = null;
	String inputDate = "2023-05-12";
	main5();
	SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
//			date = inputFormat.parse(inputDate);
	SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy");
	outputDate = outputFormat.format(date);
	System.out.println("Bharat Check DAte-->" + outputDate);
    }

    public static void main5() {
	String value = "2023-07-23";
	String formatedVal = "";
	if (value != null) {
	    if (!value.equals("") && !value.equals("null")) {
		if (value.contains("-")) {
		    String[] obj = value.split("-");
		    formatedVal = obj[2] + "-" + obj[1] + "-" + obj[0];
		}
	    }
	}
	System.out.println("Bharat Check formated check--->" + formatedVal);
    }

    public static void main4(String[] args) {
	Map<String, String> map1 = new HashMap<>();
	map1.put("Bharat1", "value1");
	map1.put("Bharat2", "value2");
	map1.put("Bharat3", "value3");

	Map<String, String> map2 = new HashMap<>();
	map1.put("Bharat1", "value1");
	map1.put("Bharat8y624r9", "value2");
	map2.putAll(map1);

	System.out.println(map2);

    }

    public static void main3(String[] args) {
	String rawResp = "My Name is :Bharat";
	String[] tempdata = rawResp.split(":");
	if (tempdata.length > 1) {
	    String Transaction_Id = tempdata[1].trim();
	    System.out.println(Transaction_Id);

//			IndividualMapData.put("Transaction_Id", Transaction_Id);
//			logger.info("Transaction ID ------->" + Transaction_Id);
//			logger.info("Bharat check GetEXTData transaction ID------>" + IndividualMapData);
//			OperationUtillity.saveTxnID(PINSTID, IndividualMapData, j);
//			logger.info("saveTxnID CALLED FOR PINSTID------------------->" + PINSTID);
	}
    }

    public static void main2(String[] args) {
	String inputAddress1 = "New Ar123 ";
	String splittedAdderss1 = "ddd";
	String[] a = inputAddress1.split(":");
	if (a.length > 1) {

	    splittedAdderss1 = a[1].trim();
	}
	System.out.println(splittedAdderss1);
//			Integer i = splittedAdderss1.length-1;
//			String addressLine1 = splittedAdderss1[0]+","+splittedAdderss1[1]+splittedAdderss1[2];
//			String addressLine2 = splittedAdderss1[3]+","+splittedAdderss1[4]+","+splittedAdderss1[5];
//			
//			String city = splittedAdderss1[i-3];
//			String state = splittedAdderss1[i-2];
//			String postalCode = splittedAdderss1[i];

//	    System.out.println("Address--->" + splittedAdderss1[0] + " " + splittedAdderss1[1]);
//		System.out.println(splittedAdderss1[splittedAdderss1.length]);

//		String inputAddress= "5674-222, Plot No.8976, Kohinoor Indl. Estate, , New Area,  M G Road, Mono Railway Station, Mumbai, Mumbai, MAHARASHTRA, India, 400004,";
//		
//		char[] c = inputAddress.toCharArray();
//		System.out.println(c);
//		String particular_AddressLine1 = "";
//		String particular_AddressLine2 = "";
//		
//		System.out.println(inputAddress.contains(","));
//		if( inputAddress.contains(",")) {
//			String splittedinputAddress[] = inputAddress.split(",");
//			
//			System.out.println("Splitted Tring "+splittedinputAddress.toString());
//
//			particular_AddressLine1 = splittedinputAddress[0] + "," + splittedinputAddress[1] + "," + splittedinputAddress[2] + ","
//					+ splittedinputAddress[3] + "," + splittedinputAddress[4] + "," + splittedinputAddress[5];
//
//			particular_AddressLine2 = splittedinputAddress[6] + "," + splittedinputAddress[7] + "," + splittedinputAddress[8] + ","
//					+ splittedinputAddress[9] + "," + splittedinputAddress[10];
//
//		}
//		System.out.println("Address Line 1-->  "+particular_AddressLine1);
//		System.out.println("Address Line 1-->  "+particular_AddressLine2);
//			

    }

//	static String str = "Static Check";
//
//	public static String rotateDate(String value) {
//
//		String formatedVal = "";
//		if (value != null) {
//			if (!value.equals("") && !value.equals("null")) {
//				if (value.contains("-")) {
//					String[] obj = value.split("-");
//					formatedVal = obj[2] + "-" + obj[1] + "-" + obj[0];
//				}
//			}
//		}
//		return formatedVal;
//
//	}
//
//	public static void main1(String[] args) throws ParseException {
//
//		System.out.println(str);
//		getROIData(pinstid, facility, con)
//		System.out.println(Test2.rotateDate("2024-06-20"));
//				Test2.showHi();
//				System.out.println(str);
//		
//		String AcNo = "012345";
//
//		System.out.println(AcNo.substring(0, 3));
//

//
//	public static void showHi() {
//
//		str = "Hii";
//		System.out.println(str);
//	}
//

    public static void main1(String[] args) {

	String date = "";
	LocalDateTime datetime = LocalDateTime.now();

	System.out.println("Current Date Time ---->" + datetime);

	List<String> l1 = new ArrayList<>();
	l1.add("Bharat");
	l1.add("Bharat1");
	l1.add("Bharat2");
	l1.add("Bharat3");

	System.out.println(l1.get(3));

	Map<String, String> resultMap = new HashMap<>();
	resultMap.put("Parent", "SuCCess");
	resultMap.put("Child1", "SucceSS");
	resultMap.put("Child2", "Success");
	resultMap.put("Child3", "Success");
	resultMap.put("Child4", "Success");
	resultMap.put("Child5", "Success");

//        boolean allSuccess = resultMap.values().stream().allMatch(value -> value.equals("Success"));
	boolean allSuccess = resultMap.values().stream().allMatch(value -> value.equalsIgnoreCase("Success"));

	if (allSuccess) {
	    System.out.println("All values are Success.");
	    // Your code to handle the case when all values are success.
	} else {
	    System.out.println("Not all values are Success.");
	    // Your code to handle the case when not all values are success.
	}
    }

//        for (String value : resultMap.values()) {
//            if ("Failed".equals(value)) {
//                allSuccess = false;
//                break;
//            }
//        }
//
//        if (allSuccess) {
//            System.out.println("All keys have a value of 'Success'.");
//        } else {
//            System.out.println("At least one key has a value of 'Failed'.");
//        }

//		String s1 = "My name is : Bharat Burle";
//		if (s1.contains(":")) {
//			System.out.println(s1.split(":")[1].trim());
//			
//			
//			
//			List <String> mk = new ArrayList<>();
//			mk.add("Bharat");
//			mk.add("Mintu");
//			mk.add("Shree");
//			mk.add(0,"10");
//			
//			System.out.println(mk);
//			System.out.println(mk.size());
//			System.out.println(String.valueOf(mk.size()));
//			
//			System.out.println(Integer.parseInt(mk.get(0)));
//			
//		}
//		String rawResp = "The Collateral id : BVI12721005 Lodged successfully";
//		String Collateral_Id = null;
//
//		int startIndex = rawResp.indexOf(":") + 2;  // Adjusting for the space after ":"
//		int endIndex = rawResp.indexOf(" ", startIndex);
//
//		if (endIndex == -1) {
//		    Collateral_Id = rawResp.substring(startIndex).trim();
//		} else {
//		    Collateral_Id = rawResp.substring(startIndex, endIndex).trim();
//		}

//		System.out.println("Collateral_Id: " + Collateral_Id);
    /*
     * String rawResp = "The Collateral id : BVI12721005 Lodged successfully";
     * Matcher matcher = Pattern.compile("BVI\\d+").matcher(rawResp); String
     * extractedString = matcher.find() ? matcher.group() : "";
     * System.out.println("Extracted String: " + extractedString);
     */

    /*
     * String rawResp = "The Collateral id : BVI12721005 Lodged successfully";
     * 
     * String extractedString = "";
     * 
     * Scanner scanner = new Scanner(rawResp); while (scanner.hasNext()) { if
     * (scanner.next().equals(":")) { extractedString = scanner.next(); break; } }
     * scanner.close();
     * 
     * System.out.println("Extracted String: " + extractedString);
     */
//		  String rawResp = "The Collateral id :     6474gfhstsjsj Lodged successfully";
//
//	        String extractedString = Arrays.stream(rawResp.split(":"))
//	                .skip(1) // Skip the part before ":"
//	                .map(String::trim)
//	                .findFirst() // Get the first part after ":"
//	                .map(s -> s.split(" ")[0]) // Extract the first word
//	                .orElse("");
//
//	        System.out.println(" " + extractedString);
//	        
//	        List<String> facilities = new ArrayList<>();
//	        facilities.add("Cash Credit");
//	        facilities.add("Cash Credit 1");
//	        facilities.add("Standby Letter of Credit");
//	        
//	        Map<String, String> facilityToLimitAnswerMap = new HashMap<>();
//	        int count = 0;
//	        try {
//	            for (String facility : facilities) {
//	            	count++;
//	            	System.out.println("Fac "+count+"     "+ facility);
//	            	
//
//	                    }
//
//	        }catch(Exception e) {
//	        	
//	        }

//		String inputAddress= "5674-222, Plot No.8976, Kohinoor Indl. Estate, , New Area,  M G Road, Mono Railway Station, Mumbai, Mumbai, MAHARASHTRA, India, 400004,";
//		
//		char[] c = inputAddress.toCharArray();
//		System.out.println(c);
//		String particular_AddressLine1 = "";
//		String particular_AddressLine2 = "";
//		
//		System.out.println(inputAddress.contains(","));
//		if( inputAddress.contains(",")) {
//			String splittedinputAddress[] = inputAddress.split(",");
//			
//			System.out.println("Splitted Tring "+splittedinputAddress.toString());
//
//			particular_AddressLine1 = splittedinputAddress[0] + "," + splittedinputAddress[1] + "," + splittedinputAddress[2] + ","
//					+ splittedinputAddress[3] + "," + splittedinputAddress[4] + "," + splittedinputAddress[5];
//
//			particular_AddressLine2 = splittedinputAddress[6] + "," + splittedinputAddress[7] + "," + splittedinputAddress[8] + ","
//					+ splittedinputAddress[9] + "," + splittedinputAddress[10];
//
//		}
//		System.out.println("Address Line 1-->  "+particular_AddressLine1);
//		System.out.println("Address Line 1-->  "+particular_AddressLine2);
//	
//		
//		

//
//		        String inputString = "5674-222, Plot No.8976, Kohinoor Indl. Estate, , New Area, M G Road, Mono Railway Station, Mumbai, Mumbai, MAHARASHTRA, India, 400004,";
//
//		        // Split the input string by comma
//		        String[] splitStrings = inputString.split(",");
//
//		        // Create new strings from the split parts
//		        for (String part : splitStrings) {
//		            // Trim any leading or trailing spaces
//		            String trimmedPart = part.trim();
//
//		            // Print or process the trimmed part as needed
//		            System.out.println(trimmedPart);
//		        }

//		
//		if (inputAddress.contains(",")) {
//			inputAddress = inputAddress.split(",");
//
//			try {
//				particular_AddressLine1 = inputAddress[0] + "," + inputAddress[1] + "," + inputAddress[2] + ","
//						+ inputAddress[3];
//				logger.info("particular_AddressLine1 -->" + particular_AddressLine1);
//			} catch (Exception e) {
//
//				logger.info("particular_AddressLine1::" + e.fillInStackTrace());
//			}
//			try {
//				particular_AddressLine2 = inputAddress[4] + "," + inputAddress[5] + "," + inputAddress[6] + ","
//						+ inputAddress[7];
//				logger.info("particular_AddressLine2 -->" + particular_AddressLine2);
//			} catch (Exception e) {
//				logger.info("particular_AddressLine2:: " + e.fillInStackTrace());
//			}
//		}
//		

//		
//	        
//		System.out.println((100)*(100/100));
//		
//		
//	        Map<String, List<String>> myMap = new HashMap<>();
//
//	        List<String> list = new ArrayList <>();
//	        
//	        list.add("");
//	        list.add(null);
//	        list.add("Bharat2");
//	        list.add("Bharat3");
//	        list.add("Bharat4");

//	        System.out.println(!list.isEmpty() +" :: "+ list.size());
//	        
//	        if(!list.isEmpty()) {
//	        	System.out.println("Bharat CHeck---"+list);
//	        }
//	        
//	        
//	  
//	                List<String> stringList = new ArrayList<>();
//	                stringList.add("Hello");
//	                stringList.add("");
//	                stringList.add("World");
//	                stringList.add("");
//
//	                
//	                System.out.println(stringList);
//	                for (int i = 0; i < stringList.size(); i++) {
//	                    String currentString = stringList.get(i);
//
//	                    if (!currentString.isEmpty()) {
//	                        // Only enter this block if the string is not empty
//	                        System.out.println("Processing non-empty string: " + currentString);
//	                        // You can add your desired code here
//	                    } else {
//	                        // Skip processing empty strings
//	                        System.out.println("Skipping empty string at index " + i);
//	                    }
//	                }
//	                
//	
//
//	    

    // Add some data to the map
//	        myMap.put("CC",Arrays.asList ("123", "456"));
//	        myMap.put("CC1", Arrays.asList("899", "864","8784","8373"));
//	        myMap.put("BG", Arrays.asList("999", "984"));
//
//	        for (Map.Entry<String, List<String>> entry : myMap.entrySet()) {
//	            String key = entry.getKey();
//	            List<String> values = entry.getValue();
//
//	            System.out.println("Key: " + key);
//	            System.out.println("Values: " + values);
//	        }

//	        // Method 2: Using Java Streams
//	        myMap.forEach((key, values) -> {
//	            System.out.println("Key: " + key);
//	            System.out.println("Values: " + values);
//	        });

//	changedDateFormat("2023-09-04");
//
//	}
//	public static String changedDateFormat(String inputDate) {
//		String outputDate="";
//		Date date = null;
//		try {
//			SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
//			date = inputFormat.parse(inputDate);
//			SimpleDateFormat outputFormat = new SimpleDateFormat("dd-MM-yyyy");
//			 outputDate = outputFormat.format(date);
//		} catch (ParseException e) {
//			OperationUtillity.traceException(e);
//		}
//		System.out.println(outputDate);
//		return outputDate;
//	}

//        // Create a list to store the unique customer data
//        List<Map<String, String>> uniqueCustomerDataList = new ArrayList<>();
//
//        // Sample data
//        List<Map<String, String>> customerDataList = new ArrayList<>();
//        customerDataList.add(createCustomerMap("Cash Credit", "533064947", "026151000009"));
//        customerDataList.add(createCustomerMap("Overdraft", "533064947", "000505023905"));
//        customerDataList.add(createCustomerMap("Drop Line Overdraft", "533064947", "000505023907"));
//        customerDataList.add(createCustomerMap("Overdraft", "533064947", "000505023908"));
//        customerDataList.add(createCustomerMap("Cash Credit", "527665278", "026151000007"));
//
//        for (Map<String, String> customerEntry : customerDataList) {
//            // Extract customer ID
//            long custId = Long.parseLong(customerEntry.get("Custid"));
//
//            // Check if the customer ID is already in the unique list
//            boolean isDuplicate = false;
//            for (Map<String, String> uniqueEntry : uniqueCustomerDataList) {
//                long uniqueCustId = Long.parseLong(uniqueEntry.get("Custid"));
//                if (uniqueCustId == custId) {
//                    isDuplicate = true;
//                    break;
//                }
//            }
//
//            // If it's not a duplicate, add it to the unique list
//            if (!isDuplicate) {
//                uniqueCustomerDataList.add(customerEntry);
//            }
//        }
//
//        // Print the unique customer data list
//        for (Map<String, String> uniqueEntry : uniqueCustomerDataList) {
//            System.out.println(uniqueEntry);
//            
//        }
//        System.out.println("uniqueEntry--->"+uniqueCustomerDataList.toString());
//        System.out.println("Size of map-"+uniqueCustomerDataList.size());
//		

//    }

    // Helper method to create a customer map
//    private static Map<String, String> createCustomerMap(String facility, String custId, String accountNo) {
//        Map<String, String> customerEntry = new HashMap<>();
//        customerEntry.put("facility", facility);
//        customerEntry.put("Custid", custId);
//        customerEntry.put("Account no", accountNo);
//        return customerEntry;
//    }
}
