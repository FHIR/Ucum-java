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

package org.fhir.ucum;

import java.util.Date;
import java.util.List;

/**
 * The content of ucum-essence.xml. Immutable once constructed, as is everything in it,
 * so a model can be shared between threads
 */
public class UcumModel {

	/**
	 * version="1.7"
	 */
	private final String version;
	
	/**
	 * revision="$Revision: 1.1 $"
	 */
	private final String revision;
	
	/**
	 * date this revision was made public
	 */
	private final Date revisionDate;
	
	private final List<Prefix> prefixes;
	private final List<BaseUnit> baseUnits;
	private final List<DefinedUnit> definedUnits;
	
	/**
	 * @param version
	 * @param revision
	 * @param revisionDate
	 * @param prefixes - copied
	 * @param baseUnits - copied
	 * @param definedUnits - copied
	 */
	public UcumModel(String version, String revision, Date revisionDate, List<Prefix> prefixes, List<BaseUnit> baseUnits, List<DefinedUnit> definedUnits) {
		super();
		this.version = version;
		this.revision = revision;
		this.revisionDate = revisionDate == null ? null : new Date(revisionDate.getTime());
		this.prefixes = List.copyOf(prefixes);
		this.baseUnits = List.copyOf(baseUnits);
		this.definedUnits = List.copyOf(definedUnits);
	}

	/**
	 * @return the prefixes (not modifiable)
	 */
	public List<Prefix> getPrefixes() {
		return prefixes;
	}

	/**
	 * @return the baseUnits (not modifiable)
	 */
	public List<BaseUnit> getBaseUnits() {
		return baseUnits;
	}

	/**
	 * @return the units (not modifiable)
	 */
	public List<DefinedUnit> getDefinedUnits() {
		return definedUnits;
	}

	/**
	 * @return the revision
	 */
	public String getRevision() {
		return revision;
	}

	/**
	 * @return the revisionDate (a copy - Date is mutable)
	 */
	public Date getRevisionDate() {
		return revisionDate == null ? null : new Date(revisionDate.getTime());
	}

	/**
	 * @return the version
	 */
	public String getVersion() {
		return version;
	}

	public Unit getUnit(String code) {
		for (Unit unit : getBaseUnits()) {
			if (unit.getCode().equals(code))
				return unit;
		}
		for (Unit unit : getDefinedUnits()) {
			if (unit.getCode().equals(code))
				return unit;
		}
		return null;
	}
	
	public BaseUnit getBaseUnit(String code) {
		for (BaseUnit unit : getBaseUnits()) {
			if (unit.getCode().equals(code))
				return unit;
		}
		return null;
	}

}
