* Temperatures on scales with an offset from zero (`Cel`, `[degF]`, and the new `[degRe]`) are supported when the unit stands alone: `convert()` (e.g. `100 [degF]` -> `37.78 Cel`, `373.15 K` -> `100 Cel`) and `getCanonicalForm()` (`37 Cel` -> `310.15 K`) go through kelvin, and `getCanonicalUnits()`, `isComparable()` and `validateCanonicalUnits()` treat them as `K`. These used to throw "Not handled yet". A value in a unit that has one of them as a part (`Cel/h`) still can't be converted, and throws
* New special unit handler for `[degRe]` (Réaumur: 5/4 K, 0 °Ré at 273.15 K)
* `SpecialUnitHandler.getOffset()` now has a documented meaning: what is added to a value before it is multiplied by `getValue()`, i.e. the negated value of absolute zero on the scale. The `Cel` offset changes from `-273.15` to `273.15`, and the `[degF]` offset from `32` to `459.67`. Code that calls `getOffset()` directly (or has its own handlers) needs to follow; `[degF]`'s factor (5/9) is also now computed to 24 digits (it was `0.6`)
* Parser: follow the UCUM grammar more closely. These used to be accepted, and are now invalid:
  * `/` other than at the start of the whole expression after another operator (`mg//dL`, `mg./dL`), or at the start of a bracketed term (`(/s)`, `m.(/s)`)
  * a `)` that closes nothing (`m)`, `m/s)`)
  * two annotations in a row (`m{a}{b}`, `{a}{b}`), and a `{` inside an annotation (`{a{b}`)
  * a sign on a number (`-2`, `m.-2`, `m/+3`) - only an exponent can have one (`m+2`)
  * the empty unit (`""`): `validate("")` now reports "The unit is empty" (unity is `1`)
* Parser: an annotation after a number or a bracketed term (`10{a}`, `(m){a}`) is accepted, as UCUM's own common units use it (`/100{WBC}`, `g/(8.h){shift}`), though the grammar doesn't have it
* In arithmetic (`getCanonicalUnits()`, `getCanonicalForm()`, `convert()`, `multiply()`, `divideBy()`), a pair or unit with no units (`""`) is unity, as `1` (they used to assert that the unit was not empty)
* Clearer error messages for grammar errors (e.g. "Unexpected ')': the unit was not parsed completely")
