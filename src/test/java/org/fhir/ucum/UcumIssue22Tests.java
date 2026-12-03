package org.fhir.ucum;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Temperatures on scales with an offset from zero (Cel, [degF], [degRe]): converted through
 * kelvin when the unit stands alone; as part of a larger unit (Cel/h), a value can't be.
 */
public class UcumIssue22Tests extends UcumServiceTest{

  private double convert(String value, String from, String to) throws UcumException {
    return Double.parseDouble(ucumService.convert(new Decimal(value, 15), from, to).asDecimal());
  }

  @Test
  public void testDegreeConversion() throws IOException, UcumException {
    Assertions.assertEquals(373.15, convert("100", "Cel", "K"), 1e-10);
    Assertions.assertEquals(37.7777777778, convert("100", "[degF]", "Cel"), 1e-9);
    Assertions.assertEquals(-40, convert("-40", "Cel", "[degF]"), 1e-10);
    Assertions.assertEquals(100, convert("373.15", "K", "Cel"), 1e-10);
    Assertions.assertEquals(100, convert("80", "[degRe]", "Cel"), 1e-10);
    Assertions.assertEquals(-459.67, convert("0", "K", "[degF]"), 1e-10);

    Assertions.assertThrows(UcumException.class, () -> {
      ucumService.convert(new Decimal("1", 15), "Cel/h", "K/h");
    });
    Assertions.assertThrows(UcumException.class, () -> {
      ucumService.convert(new Decimal("1", 15), "Cel", "m");
    });
  }

  @Test
  public void testDegreeCanonicalForm() throws IOException, UcumException {
    Pair c = ucumService.getCanonicalForm(new Pair(new Decimal("37"), "Cel"));
    Assertions.assertEquals("K", c.getCode());
    Assertions.assertEquals(310.15, Double.parseDouble(c.getValue().asDecimal()), 1e-10);
    Pair f = ucumService.getCanonicalForm(new Pair(new Decimal("98.6"), "[degF]"));
    Assertions.assertEquals("K", f.getCode());
    Assertions.assertEquals(310.15, Double.parseDouble(f.getValue().asDecimal()), 1e-10);
    Assertions.assertEquals("K", ucumService.getCanonicalUnits("Cel"));
    Assertions.assertEquals("K", ucumService.getCanonicalUnits("[degF]"));
    Assertions.assertTrue(ucumService.isComparable("Cel", "[degF]"));
    Assertions.assertFalse(ucumService.isComparable("Cel", "kg"));
    Assertions.assertNull(ucumService.validateCanonicalUnits("Cel", "K"));
    Assertions.assertThrows(UcumException.class, () -> {
      ucumService.getCanonicalForm(new Pair(new Decimal("1"), "Cel/h"));
    });
  }

}
