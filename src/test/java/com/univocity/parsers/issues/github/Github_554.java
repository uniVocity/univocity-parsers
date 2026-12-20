package com.univocity.parsers.issues.github;

import com.univocity.parsers.csv.*;
import org.testng.annotations.*;

import java.io.*;
import java.util.*;

import static org.testng.Assert.*;

/**
 * From: https://github.com/univocity/univocity-parsers/issues/554
 */
public class Github_554 {

	@DataProvider
	public Object[][] quotedFields() {
		return new Object[][]{
				{",", "\"a\0b\"", "a\0b"},
				{",", "\"a\0b\"\n", "a\0b"},
				{",", "\"a\"\"\0b\"\n", "a\"\0b"},
				{"||", "\"\0a\0\0b\0\"", "\0a\0\0b\0"}
		};
	}

	@Test(dataProvider = "quotedFields")
	public void preservesNulInQuotedFields(String delimiter, String field, String expected) {
		CsvParserSettings settings = new CsvParserSettings();
		settings.getFormat().setDelimiter(delimiter);
		String input = "first" + delimiter + field;
		List<String[]> rows = new CsvParser(settings).parseAll(new StringReader(input));

		assertEquals(rows.size(), 1);
		assertEquals(rows.get(0), new String[]{"first", expected});
	}
}
