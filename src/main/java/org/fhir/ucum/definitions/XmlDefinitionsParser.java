/*******************************************************************************
BSD 3-Clause License

Copyright (c) 2006+, Health Intersections Pty Ltd
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

* Redistributions of source code must retain the above copyright notice, this
  list of conditions and the following disclaimer.

* Redistributions in binary form must reproduce the above copyright notice,
  this list of conditions and the following disclaimer in the documentation
  and/or other materials provided with the distribution.

* Neither the name of the copyright holder nor the names of its
  contributors may be used to endorse or promote products derived from
  this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

 *******************************************************************************/

package org.fhir.ucum.definitions;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.fhir.ucum.BaseUnit;
import org.fhir.ucum.Decimal;
import org.fhir.ucum.DefinedUnit;
import org.fhir.ucum.Prefix;
import org.fhir.ucum.UcumException;
import org.fhir.ucum.UcumModel;
import org.fhir.ucum.Utilities;
import org.fhir.ucum.Value;
import org.fhir.ucum.utils.XmlUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * Parses the file ucum-essense.xml
 * 
 * @author Grahame Grieve
 *
 */

public class XmlDefinitionsParser implements DefinitionsProvider {

	public UcumModel parse(String filename) throws UcumException  {
	  try {
	    return parse(new FileInputStream(new File(filename)));
    } catch (Exception e) {
      throw new UcumException(e);
    } 
	}

	public UcumModel parse(InputStream stream) throws UcumException {
	  try {
	    Document doc = XmlUtils.parseDOM(stream);
	    Element element = doc.getDocumentElement();

	    if (!element.getNodeName().equals("root")) 
	      throw new UcumException("Unable to process XML document: expected 'root' but found '"+element.getNodeName()+"'");
          String dt = element.getAttribute("revision-date");
        Date date;
        if (dt.length() > 25) {
          // old format: $Date: 2017-11-21 19:04:52 -0500"
          DateFormat fmt = new SimpleDateFormat("yyyy-MM-dd' 'HH:mm:ss' 'Z");
          date = fmt.parse(dt.substring(7, 32));
        } else {
          DateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
          date = fmt.parse(dt);
        }
	    List<Prefix> prefixes = new ArrayList<Prefix>();
	    List<BaseUnit> baseUnits = new ArrayList<BaseUnit>();
	    List<DefinedUnit> definedUnits = new ArrayList<DefinedUnit>();
	    Element focus = XmlUtils.getFirstChild(element);
	    while (focus != null) {
	      if (focus.getNodeName().equals("prefix"))
	        prefixes.add(parsePrefix(focus));
	      else if (focus.getNodeName().equals("base-unit"))
	        baseUnits.add(parseBaseUnit(focus));
	      else if (focus.getNodeName().equals("unit"))
	        definedUnits.add(parseUnit(focus));
	      else
	        throw new UcumException("unknown element name "+focus.getNodeName());
	      focus = XmlUtils.getNextSibling(focus);
	    }
	    return new UcumModel(element.getAttribute("version"), element.getAttribute("revision"), date, prefixes, baseUnits, definedUnits);
	  } catch (Exception e) {
	    throw new UcumException(e);
	  }
	}


	private DefinedUnit parseUnit(Element x) throws IOException, UcumException  {
		String code = x.getAttribute("Code");
		return new DefinedUnit(code, x.getAttribute("CODE"),
				XmlUtils.getNamedChildText(x, "printSymbol"), parseNames(x), XmlUtils.getNamedChildText(x, "property"),
				"yes".equals(x.getAttribute("isMetric")), "yes".equals(x.getAttribute("isSpecial")), x.getAttribute("class"),
				parseValue(XmlUtils.getNamedChild(x, "value"), "unit "+code));
	}

	private Value parseValue(Element x, String context) throws UcumException, IOException  {
		Decimal val = null;
		if (!Utilities.noString(x.getAttribute("value"))) // special units don't have a value
			try {
				if (x.getAttribute("value").contains("."))
					val = new Decimal(x.getAttribute("value"), 24); // unlimited precision for these
				else
					val = new Decimal(x.getAttribute("value"));
			} catch (NumberFormatException e) {
				throw new UcumException("Error reading "+context+": "+e.getMessage());
			}
		return new Value(x.getAttribute("Unit"), x.getAttribute("UNIT"), val, x.getTextContent());
	}

	private BaseUnit parseBaseUnit(Element x) throws IOException {
		return new BaseUnit(x.getAttribute("Code"), x.getAttribute("CODE"),
				XmlUtils.getNamedChildText(x, "printSymbol"), parseNames(x), XmlUtils.getNamedChildText(x, "property"),
				x.getAttribute("dim").charAt(0));
	}

	private Prefix parsePrefix(Element x) throws IOException, UcumException  {
		Element value = XmlUtils.getNamedChild(x, "value");
		return new Prefix(x.getAttribute("Code"), x.getAttribute("CODE"),
				XmlUtils.getNamedChildText(x, "printSymbol"), parseNames(x), new Decimal(value.getAttribute("value"), 24));
	}

	private List<String> parseNames(Element x) {
		List<String> names = new ArrayList<String>();
		for (Element e : XmlUtils.getNamedChildren(x, "name")) {
			names.add(e.getTextContent());
		}
		return names;
	}

}
