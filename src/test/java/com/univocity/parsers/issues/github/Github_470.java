/*******************************************************************************
 * Copyright 2021 Univocity Software Pty Ltd
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/
package com.univocity.parsers.issues.github;

import com.univocity.parsers.annotations.*;
import com.univocity.parsers.conversions.*;
import com.univocity.parsers.csv.*;
import org.testng.annotations.*;

import java.io.*;
import java.util.*;

import static org.testng.Assert.*;

/**
 * From: https://github.com/uniVocity/univocity-parsers/issues/470
 */
public class Github_470 {

	public enum MyEnum {
		YES(1),
		NO(2);

		final int identifier;

		MyEnum(int identifier) {
			this.identifier = identifier;
		}

		static MyEnum forIdentifier(int id) {
			for (MyEnum e : values()) {
				if (e.identifier == id) {
					return e;
				}
			}
			throw new IllegalArgumentException("Unknown identifier: " + id);
		}
	}

	public static class MyEnumConversion implements Conversion<String, MyEnum> {
		@Override
		public MyEnum execute(String input) {
			return input == null ? null : MyEnum.forIdentifier(Integer.parseInt(input));
		}

		@Override
		public String revert(MyEnum input) {
			return input == null ? null : String.valueOf(input.identifier);
		}
	}

	public static class Bean {
		@Parsed(field = "disabledDefault", applyDefaultConversion = false)
		@Convert(conversionClass = MyEnumConversion.class)
		private MyEnum disabledDefault;

		@Parsed(field = "autoDefault")
		@Convert(conversionClass = MyEnumConversion.class)
		private MyEnum autoDefault;

		@Parsed(field = "trimmedEnum", defaultNullRead = "YES")
		@Trim
		private MyEnum trimmedEnum;
	}

	@Test
	public void testCustomConversionOnEnumFields() {
		String input = "disabledDefault,autoDefault,trimmedEnum\n1,2, NO \n2,1,\n";
		List<Bean> beans = new CsvRoutines().parseAll(Bean.class, new StringReader(input));

		assertEquals(beans.size(), 2);
		assertEquals(beans.get(0).disabledDefault, MyEnum.YES);
		assertEquals(beans.get(0).autoDefault, MyEnum.NO);
		assertEquals(beans.get(0).trimmedEnum, MyEnum.NO);
		assertEquals(beans.get(1).disabledDefault, MyEnum.NO);
		assertEquals(beans.get(1).autoDefault, MyEnum.YES);
		assertEquals(beans.get(1).trimmedEnum, MyEnum.YES);

		StringWriter out = new StringWriter();
		CsvWriterSettings writerSettings = new CsvWriterSettings();
		writerSettings.getFormat().setLineSeparator("\n");
		writerSettings.setHeaderWritingEnabled(true);
		new CsvRoutines(writerSettings).writeAll(beans, Bean.class, out);
		assertEquals(out.toString(), "disabledDefault,autoDefault,trimmedEnum\n1,2,NO\n2,1,YES\n");
	}
}
