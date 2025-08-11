package com.LsmFiServices.FiLsmController;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.WeakHashMap;

import javax.xml.soap.SOAPException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LsmFiServices.FiLsmService.AccountNoAgainstPrefixSuffixService;

@RestController
public class AccountNoAgainstPrefixSuffixController {

	@Autowired
	AccountNoAgainstPrefixSuffixService accountNoAgainstPrefixSuffixService;

	private static final Logger logger = LoggerFactory.getLogger(AccountNoAgainstPrefixSuffixController.class);

	@GetMapping("/getAccountNoAgainstPrefixSuffix")
	public WeakHashMap<String, Object> getAccountNoAgainstPrefixSuffix(@RequestParam(value = "PINSTID") String pinstId,
			@RequestParam(value = "PREFIX") String prefix, @RequestParam(value = "SUFFIX") String suffix)
			throws SQLException, IOException, SOAPException {

		logger.info("AccountNoAgainstPrefixSuffixController.getAccountNoAgainstPrefixSuffix(" + pinstId + ") = "
				+ prefix + "/" + suffix);

		WeakHashMap<String, Object> accountNumbers = accountNoAgainstPrefixSuffixService
				.getAccountNoAgainstPrefixSuffix(pinstId, prefix, suffix);

		return accountNumbers;
	}

}
