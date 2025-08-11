//package com.LsmFiServices.Utility;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.dataformat.xml.XmlMapper;
//
//@Component
//public class XmlUtils {
//
//    private static final Logger logger = LoggerFactory.getLogger(XmlUtils.class);
//
//    @Autowired
//    private static XmlMapper xmlMapper;
//
//    public static String extractValue(String xml, String tagName) throws Exception {
//	logger.info("XmlUtils.extractValue() xml==>" + xml);
//	logger.info("XmlUtils.extractValue() tagName==>" + tagName);
//	JsonNode root = xmlMapper.readTree(xml.getBytes());
//	logger.info("XmlUtils.extractValue() root==>" + root);
//	JsonNode node = root.at("/" + tagName);
//	logger.info("XmlUtils.extractValue() node==>" + node);
//
//	if (node.isMissingNode()) {
//	    logger.info("XmlUtils.extractValue() Exception==>");
//	    throw new Exception("Tag not found: " + tagName);
//	}
//	logger.info("node.asText();==>" + node.asText());
//	return node.asText();
//    }
//}
