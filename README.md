# Innoventes Spring Boot REST API - Programming Test

Spring Boot 2.7 / Java 8 REST API for the `Company` resource, with all seven tasks of the
exercise implemented.

Run it with `./mvnw spring-boot:run` (or `mvn spring-boot:run`). The application starts on
port **8100** against an in-memory H2 database, so the schema is recreated on every start.

* Swagger UI: `http://localhost:8100/swagger-ui/index.html`
* Base path: `http://localhost:8100/api/v1`

---

## API summary

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/companies` | all company records |
| GET | `/api/v1/companies/{id}` | **Task 3** - record by id |
| GET | `/api/v1/companies/company-code/{companyCode}` | **Task 4** - record by company code |
| POST | `/api/v1/companies` | create a record (**Task 5** interceptor applies) |
| PUT | `/api/v1/companies/{id}` | full update |
| PATCH | `/api/v1/companies/{id}` | **Task 7** - partial update |
| DELETE | `/api/v1/companies/{id}` | delete a record |

---

## Task 1 - Validation constraints on the existing fields

Applied on both `Company` (entity) and `CompanyDTO`.

| Field | Constraints |
| --- | --- |
| `companyName` | `@NotNull`, `@NotBlank`, `@Size(min = 5)` |
| `email` | `@NotNull`, `@Email` |
| `strength` | `@PositiveOrZero`, `@EvenNumberOrZero` (Task 6) - optional |
| `webSiteURL` | none - optional |

The literal rules (minimum length, company code format) live in
`validation/ValidationConstants.java` so the entity, the DTO and the tests share a single
definition.

All constraint messages are externalised in `src/main/resources/i18n/errorMessages.properties`
and resolved through the existing `MessageSource`, which keeps the project's i18n approach
intact.

> Note: the exercise sheet lists `webSiteURL` as the DB column name while the given code base
> maps the field to the `website_url` column. The existing mapping was left untouched, since
> Task 1 only asks for validation constraints. Change the `@Column(name = ...)` value in
> `Company` if the literal column name is required.

## Task 2 - New `companyCode` field

```java
@Pattern(regexp = "^[A-Za-z]{2}[0-9]{2}[EeNn]$", message = "{company.code.invalid.format}")
@Column(name = "company_code", unique = true, length = 5)
private String companyCode;
```

* Optional - `@Pattern` passes on a `null` value, and H2 allows several `NULL`s in a unique index.
* Format - 2 letters, 2 digits, then `E` or `N`, all case insensitive, 5 characters in total.
* Uniqueness - enforced by the DB constraint *and* checked up front in `CompanyServiceImpl`
  (`existsByCompanyCode` / `existsByCompanyCodeAndIdNot`) so the client gets a readable
  `400` validation error naming the field instead of a raw constraint violation.

## Task 3 & Task 4 - Retrieve by id and by company code

Both delegate to `CompanyService` and raise the project's `ResourceNotFoundException`, which
the existing `ApplicationExceptionHandler` turns into a `404` with a localized message.

A dedicated `/companies/company-code/{companyCode}` sub-path is used rather than overloading
`/companies/{id}`, because `{id}` is bound to a `Long` and a non numeric value would fail type
conversion before reaching the controller.

## Task 5 - Interceptor for POST requests

`interceptor/PostRequestPayloadInterceptor.java`

* Scoped to POST requests carrying a JSON payload (`shouldNotFilter`), registered for
  `/api/v1/*` in `config/WebConfig.java`.
* Reads the payload, and when `webSiteURL` is not a valid URL it rewrites the field to `null`
  before the payload reaches the message converters, so the controller and the database never
  see an unusable URL. Every other field is forwarded untouched.
* A malformed JSON body is passed through unchanged, so the normal `400`/`422` parsing error is
  still produced by Spring instead of being masked here.

**Why a filter and not a `HandlerInterceptor`:** `preHandle` runs before the message converters,
but the servlet request body is a one-shot stream and a `HandlerInterceptor` has no way to
replace it. Wrapping the request (`CachedBodyHttpServletRequest`) in a filter is the extension
point that can actually rewrite a payload. `RequestBodyAdvice` is the other valid option; it
mutates the already deserialized object rather than the payload itself.

URL validity is decided by `util/URLValidator.java`: a scheme (`http`, `https`, `ftp`) plus a
host name with a top level domain is required, so `https://innoventes.com` is accepted while
`www.innoventes.com` and `not a url` are not.

## Task 6 - `@EvenNumberOrZero` annotation

* `validation/constraints/EvenNumberOrZero.java`
* `validation/validator/EvenNumberOrZeroValidatorForInteger.java`
* `validation/validator/EvenNumberOrZeroValidatorForLong.java`

Two validators are registered rather than one on `Number`, so the annotation applies to
`Integer` and `Long` only, as specified. `null` is treated as valid, which keeps the constraint
usable on the non mandatory `strength` field; negative even values satisfy this constraint and
are rejected by `@PositiveOrZero` instead.

## Task 7 - Partial update (PATCH)

`PATCH /api/v1/companies/{id}` accepts a payload with only the fields to be changed.

The implementation in `CompanyServiceImpl#patchCompany`:

1. loads the stored record (`404` when missing) and maps it to a `CompanyDTO`;
2. merges the payload on to that DTO with `ObjectMapper#readerForUpdating`, so absent fields
   keep their stored value while Jackson still performs type conversion and rejects unknown
   properties. An explicit `null` in the payload does clear the field, which is how a client
   removes an optional value;
3. validates the **resulting** record against every constraint of Tasks 1, 2 and 6 using the
   application `Validator`, so a partial update can never leave the record invalid;
4. checks the company code uniqueness and saves.

## Error responses

`ValidationExceptionDetails` now reports the offending `field` and `invalidValue` in addition to
the message. `ValidationError` already declared those properties but nothing populated them, so
validation failures used to come back without saying which field failed.

```json
{
  "timestamp": "12-12-2026 11:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validations failed",
  "path": "/api/v1/companies",
  "errors": [
    {
      "objectName": "companyDTO",
      "field": "companyName",
      "invalidValue": "ACME",
      "message": "Company name should be at least 5 characters of length"
    }
  ]
}
```

---

## Trying it out

```bash
# create - the invalid webSiteURL is reset to null by the Task 5 interceptor
curl -i -X POST http://localhost:8100/api/v1/companies \
  -H 'Content-Type: application/json' \
  -d '{"companyName":"Innoventes Technologies","email":"careers@innoventes.com",
       "strength":120,"webSiteURL":"not a url","companyCode":"IN22E"}'

# retrieve by id (Task 3)
curl -i http://localhost:8100/api/v1/companies/1

# retrieve by company code (Task 4)
curl -i http://localhost:8100/api/v1/companies/company-code/IN22E

# partial update (Task 7)
curl -i -X PATCH http://localhost:8100/api/v1/companies/1 \
  -H 'Content-Type: application/json' \
  -d '{"strength":130}'

# validation failures
curl -i -X POST http://localhost:8100/api/v1/companies \
  -H 'Content-Type: application/json' \
  -d '{"companyName":"ACME","email":"not-an-email","strength":-3,"companyCode":"A1B2C"}'
```

The last call returns `400` with one error per broken rule: company name too short, invalid
email, strength neither positive nor even, and an invalid company code format.

## Tests

`src/test/java` holds unit tests for the custom constraint validators, the company code pattern
and the URL validator:

```bash
./mvnw test
```
